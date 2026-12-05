package com.campusconnect.CampusConnect.service;

import java.text.Normalizer;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.campusconnect.CampusConnect.dto.ItemView;
import com.campusconnect.CampusConnect.dto.MatchView;
import com.campusconnect.CampusConnect.entity.CampusItem;
import com.campusconnect.CampusConnect.entity.FoundItem;
import com.campusconnect.CampusConnect.entity.ItemMatch;
import com.campusconnect.CampusConnect.entity.LostItem;
import com.campusconnect.CampusConnect.entity.ReportStatus;
import com.campusconnect.CampusConnect.repository.FoundItemRepository;
import com.campusconnect.CampusConnect.repository.ItemMatchRepository;
import com.campusconnect.CampusConnect.repository.LostItemRepository;

@Service
public class MatchingService {
    private static final int MIN_SCORE = 50;
    private final LostItemRepository lostItems;
    private final FoundItemRepository foundItems;
    private final ItemMatchRepository matches;
    private final AuditService audit;
    private final NotificationService notifications;

    public MatchingService(LostItemRepository lostItems, FoundItemRepository foundItems, ItemMatchRepository matches,
            AuditService audit,NotificationService notifications) {
        this.lostItems = lostItems; this.foundItems = foundItems; this.matches = matches; this.audit=audit; this.notifications=notifications;
    }

    @Transactional
    public void recalculateForLost(long id) {
        LostItem lost = lostItems.findById(id).orElse(null);
        if (lost != null) recalculate(lost, foundItems.findByReportStatusIn(List.of(ReportStatus.OPEN, ReportStatus.MATCHED)));
    }

    @Transactional
    public void recalculateForFound(long id) {
        FoundItem found = foundItems.findById(id).orElse(null);
        if (found != null) recalculate(lostItems.findByReportStatusIn(List.of(ReportStatus.OPEN, ReportStatus.MATCHED)), found);
    }

    @Transactional
    public void removeForLost(long id) {
        List<ItemMatch> stale = matches.findByLostItem_Id(id);
        Set<Long> affectedFoundIds = new HashSet<>();
        for (ItemMatch match : stale) affectedFoundIds.add(match.getFoundItem().getId());
        matches.deleteAll(stale);
        for (ItemMatch match : stale) {
            FoundItem found = match.getFoundItem();
            if (affectedFoundIds.remove(found.getId())) {
                setMatched(found, matches.countByFoundItem_Id(found.getId()) > 0);
            }
        }
    }

    @Transactional
    public void removeForFound(long id) {
        List<ItemMatch> stale = matches.findByFoundItem_Id(id);
        Set<Long> affectedLostIds = new HashSet<>();
        for (ItemMatch match : stale) affectedLostIds.add(match.getLostItem().getId());
        matches.deleteAll(stale);
        for (ItemMatch match : stale) {
            LostItem lost = match.getLostItem();
            if (affectedLostIds.remove(lost.getId())) {
                setMatched(lost, matches.countByLostItem_Id(lost.getId()) > 0);
            }
        }
    }

    private void recalculate(LostItem lost, List<FoundItem> candidates) {
        List<ItemMatch> existing = matches.findByLostItem_Id(lost.getId());
        Set<Long> active = new HashSet<>();
        boolean hasMatch = false;
        for (FoundItem found : candidates) {
            Score result = score(lost, found);
            if (result.value < MIN_SCORE) continue;
            ItemMatch match = matches.findByLostItem_IdAndFoundItem_Id(lost.getId(), found.getId()).orElseGet(ItemMatch::new);
            boolean isNew=match.getId()==null;
            match.setLostItem(lost); match.setFoundItem(found); match.setScore(result.value);
            match.setMatchingReasons(String.join(";", result.reasons));
            matches.save(match); active.add(found.getId()); hasMatch = true;
            if(isNew) notifyMatch(lost,found,match);
            if (found.getReportStatus() == ReportStatus.OPEN) found.setReportStatus(ReportStatus.MATCHED);
        }
        matches.deleteAll(existing.stream().filter(m -> !active.contains(m.getFoundItem().getId())).toList());
        setMatched(lost, hasMatch);
        for (FoundItem candidate : candidates) setMatched(candidate, matches.countByFoundItem_Id(candidate.getId()) > 0);
    }

    private void recalculate(List<LostItem> candidates, FoundItem found) {
        List<ItemMatch> existing = matches.findByFoundItem_Id(found.getId());
        Set<Long> active = new HashSet<>();
        boolean hasMatch = false;
        for (LostItem lost : candidates) {
            Score result = score(lost, found);
            if (result.value < MIN_SCORE) continue;
            ItemMatch match = matches.findByLostItem_IdAndFoundItem_Id(lost.getId(), found.getId()).orElseGet(ItemMatch::new);
            boolean isNew=match.getId()==null;
            match.setLostItem(lost); match.setFoundItem(found); match.setScore(result.value);
            match.setMatchingReasons(String.join(";", result.reasons));
            matches.save(match); active.add(lost.getId()); hasMatch = true;
            if(isNew) notifyMatch(lost,found,match);
            if (lost.getReportStatus() == ReportStatus.OPEN) lost.setReportStatus(ReportStatus.MATCHED);
        }
        matches.deleteAll(existing.stream().filter(m -> !active.contains(m.getLostItem().getId())).toList());
        setMatched(found, hasMatch);
        for (LostItem candidate : candidates) setMatched(candidate, matches.countByLostItem_Id(candidate.getId()) > 0);
    }

    private Score score(LostItem lost, FoundItem found) {
        int total = 0; List<String> reasons = new ArrayList<>();
        if (normalize(lost.getCategory()).equals(normalize(found.getCategory()))) { total += 40; reasons.add("Category matches (+40)"); }
        if (nameSimilar(lost.getItemName(), found.getItemName())) { total += 25; reasons.add("Item name or keywords match (+25)"); }
        if (normalize(lost.getLocation()).equals(normalize(found.getLocation()))) { total += 20; reasons.add("Location matches (+20)"); }
        long days = Math.abs(ChronoUnit.DAYS.between(lost.getEventDate(), found.getEventDate()));
        if (days <= 7) { total += 15; reasons.add("Dates are within 7 days (+15)"); }
        return new Score(Math.min(100, total), reasons);
    }

    @Transactional(readOnly = true)
    public List<MatchView> mine(String email) { return matches.findMine(email).stream().map(this::view).toList(); }

    @Transactional(readOnly = true)
    public List<MatchView> all() { return matches.findAllByOrderByScoreDesc().stream().map(this::view).toList(); }

    @Transactional(readOnly = true)
    public MatchView get(long id, String email, boolean admin) {
        ItemMatch match = matches.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));
        if (!admin && !match.getLostItem().getOwner().getEmail().equals(email) && !match.getFoundItem().getOwner().getEmail().equals(email)) throw new AccessDeniedException("You cannot view this match");
        return view(match);
    }

    private MatchView view(ItemMatch match) {
        return new MatchView(match.getId(), ItemView.publicView(match.getLostItem(), "lost-items"),
                ItemView.publicView(match.getFoundItem(), "found-items"), match.getScore(),
                match.getMatchingReasons().split(";"), match.getCalculatedAt());
    }

    private void setMatched(CampusItem item, boolean matched) {
        if (item.getReportStatus() == ReportStatus.CLOSED || item.getReportStatus() == ReportStatus.CANCELLED) return;
        ReportStatus previous=item.getReportStatus();
        item.setReportStatus(matched ? ReportStatus.MATCHED : ReportStatus.OPEN);
        if(previous!=item.getReportStatus()) audit.recordStatus(null,item instanceof LostItem?"lost-items":"found-items",item.getId(),previous.name(),item.getReportStatus().name(),"Automatic match recalculation");
        if (item instanceof LostItem lost) lostItems.save(lost);
        else if (item instanceof FoundItem found) foundItems.save(found);
    }
    private void notifyMatch(LostItem lost,FoundItem found,ItemMatch match){
        audit.record(null,"MATCH_SUGGESTED","ItemMatch",match.getId(),"Rule-based match score "+match.getScore(),null);
        notifications.send(lost.getOwner().getEmail(),"POTENTIAL_MATCH","A possible match was found","A found item may match your lost item report. Sign in to review the score and matching reasons.");
        if(!java.util.Objects.equals(lost.getOwner().getId(), found.getOwner().getId())) notifications.send(found.getOwner().getEmail(),"POTENTIAL_MATCH","A possible match was found","A lost item report may match an item you found. Sign in to review the score and matching reasons.");
    }

    private String normalize(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }
    private boolean nameSimilar(String a, String b) {
        String left = normalize(a), right = normalize(b);
        if (left.equals(right) || left.contains(right) || right.contains(left)) return true;
        Set<String> leftWords = new HashSet<>(Arrays.asList(left.split("\\s+")));
        leftWords.removeIf(word -> word.length() < 3);
        Set<String> rightWords = new HashSet<>(Arrays.asList(right.split("\\s+")));
        rightWords.removeIf(word -> word.length() < 3);
        leftWords.retainAll(rightWords);
        return !leftWords.isEmpty();
    }
    private record Score(int value, List<String> reasons) { }
}
