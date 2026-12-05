package com.campusconnect.CampusConnect.service;

import java.time.LocalDate;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.campusconnect.CampusConnect.dto.ItemView;
import com.campusconnect.CampusConnect.dto.ItemWriteRequest;
import com.campusconnect.CampusConnect.entity.CampusItem;
import com.campusconnect.CampusConnect.entity.FoundItem;
import com.campusconnect.CampusConnect.entity.LostItem;
import com.campusconnect.CampusConnect.entity.ReportStatus;
import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.repository.FoundItemRepository;
import com.campusconnect.CampusConnect.repository.LostItemRepository;
import com.campusconnect.CampusConnect.repository.UserRepository;
import com.campusconnect.CampusConnect.entity.UserRole;
import com.campusconnect.CampusConnect.entity.AccountStatus;

import jakarta.persistence.criteria.Predicate;

@Service
public class ItemService {
    private final LostItemRepository lostItems;
    private final FoundItemRepository foundItems;
    private final UserRepository users;
    private final ImageStorageService images;
    private final MatchingService matching;
    private final AuditService audit;
    private final NotificationService notifications;

    public ItemService(LostItemRepository lostItems, FoundItemRepository foundItems,
            UserRepository users, ImageStorageService images, MatchingService matching,
            AuditService audit, NotificationService notifications) {
        this.lostItems = lostItems;
        this.foundItems = foundItems;
        this.users = users;
        this.images = images;
        this.matching = matching;
        this.audit = audit;
        this.notifications = notifications;
    }

    @Transactional
    public ItemView create(String type, String email, ItemWriteRequest request, MultipartFile photo) {
        User owner = users.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        CampusItem item = type.equals("lost-items") ? new LostItem() : new FoundItem();
        copy(request, item);
        item.setOwner(owner);
        if (photo != null && !photo.isEmpty()) item.setPhotoPath(images.store(type, photo));
        CampusItem saved = save(type, item);
        audit.record(email,"REPORT_CREATED",type,saved.getId(),"Report created",null);
        audit.recordStatus(email,type,saved.getId(),null,saved.getReportStatus().name(),"Initial report status");
        if (saved instanceof LostItem lost) matching.recalculateForLost(lost.getId());
        else if (saved instanceof FoundItem found) matching.recalculateForFound(found.getId());
        String noun=type.equals("lost-items")?"lost":"found";
        notifications.send(owner.getEmail(),"REPORT_CREATED","Report submitted","Your "+noun+" item report was submitted successfully.");
        return ItemView.publicView(saved, type);
    }

    @Transactional(readOnly = true)
    public Page<ItemView> list(String type, String keyword, String category, String location,
            LocalDate from, LocalDate to, String status, int page, int size, String sortBy, String direction) {
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination values");
        if (from != null && to != null && from.isAfter(to)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date must not follow end date");
        String sort = switch (sortBy == null ? "createdAt" : sortBy) {
            case "createdAt", "eventDate", "itemName" -> sortBy == null ? "createdAt" : sortBy;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported sort field");
        };
        Sort.Direction order = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(order, sort));
        Specification<LostItem> lostSpec = specification(keyword, category, location, from, to, status);
        Specification<FoundItem> foundSpec = specification(keyword, category, location, from, to, status);
        return type.equals("lost-items")
                ? lostItems.findAll(lostSpec, pageable).map(item -> ItemView.publicView(item, type))
                : foundItems.findAll(foundSpec, pageable).map(item -> ItemView.publicView(item, type));
    }

    @Transactional(readOnly=true)
    public Page<ItemView> mine(String type,String email,int page,int size){
        if(page<0||size<1||size>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination values");
        Pageable pageable=PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt"));
        if(type.equals("lost-items"))return lostItems.findAll((root,query,cb)->cb.equal(root.get("owner").get("email"),email),pageable).map(i->ItemView.publicView(i,type));
        if(type.equals("found-items"))return foundItems.findAll((root,query,cb)->cb.equal(root.get("owner").get("email"),email),pageable).map(i->ItemView.publicView(i,type));
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Report type not found");
    }

    @Transactional(readOnly = true)
    public ItemView get(String type, long id) { return ItemView.publicView(find(type, id), type); }

    @Transactional
    public ItemView update(String type, long id, String email, boolean admin, ItemWriteRequest request, MultipartFile photo) {
        CampusItem item = find(type, id);
        authorize(item, email, admin);
        if (item.getReportStatus() == ReportStatus.CLOSED || item.getReportStatus() == ReportStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This report can no longer be edited");
        }
        String previousStatus=item.getReportStatus().name();
        String privateIdentifyingDetails = item.getIdentifyingDetails();
        copy(request, item);
        // Public report responses intentionally omit these private verification details.
        // An edit from the public form must therefore preserve them when omitted.
        if (request.identifyingDetails() == null || request.identifyingDetails().isBlank()) {
            item.setIdentifyingDetails(privateIdentifyingDetails);
        }
        if (photo != null && !photo.isEmpty()) item.setPhotoPath(images.store(type, photo));
        CampusItem saved = save(type, item);
        audit.record(email,"REPORT_UPDATED",type,saved.getId(),"Report details updated",null);
        audit.recordStatus(email,type,saved.getId(),previousStatus,saved.getReportStatus().name(),"Report updated");
        if (saved instanceof LostItem lost) matching.recalculateForLost(lost.getId());
        else if (saved instanceof FoundItem found) matching.recalculateForFound(found.getId());
        return ItemView.publicView(saved, type);
    }

    @Transactional
    public void cancel(String type, long id, String email, boolean admin) {
        CampusItem item = find(type, id);
        authorize(item, email, admin);
        if (item.getReportStatus() == ReportStatus.CLOSED) throw new ResponseStatusException(HttpStatus.CONFLICT, "Closed reports cannot be cancelled");
        String previous=item.getReportStatus().name();
        item.setReportStatus(ReportStatus.CANCELLED);
        save(type, item);
        if (item instanceof LostItem lost) matching.removeForLost(lost.getId());
        else if (item instanceof FoundItem found) matching.removeForFound(found.getId());
        audit.record(email,"REPORT_CANCELLED",type,id,"Report cancelled",null);
        audit.recordStatus(email,type,id,previous,ReportStatus.CANCELLED.name(),"Report cancelled by owner or administrator");
    }

    public org.springframework.core.io.Resource photo(String type, long id) {
        CampusItem item = find(type, id);
        if (item.getPhotoPath() == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        PathResource resource = new PathResource(images.resolve(item.getPhotoPath()));
        if (!resource.exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        return resource;
    }

    private <T extends CampusItem> Specification<T> specification(String keyword, String category, String location,
            LocalDate from, LocalDate to, String status) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<Predicate>();
            predicates.add(cb.notEqual(root.get("reportStatus"), ReportStatus.CANCELLED));
            if (status != null && !status.isBlank()) {
                try { predicates.add(cb.equal(root.get("reportStatus"), ReportStatus.valueOf(status.toUpperCase(Locale.ROOT)))); }
                catch (IllegalArgumentException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid report status"); }
            }
            if (category != null && !category.isBlank()) predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase(Locale.ROOT)));
            if (location != null && !location.isBlank()) predicates.add(cb.like(cb.lower(root.get("location")), "%" + escape(location) + "%", '\\'));
            if (keyword != null && !keyword.isBlank()) {
                String term = "%" + escape(keyword) + "%";
                predicates.add(cb.or(cb.like(cb.lower(root.get("itemName")), term, '\\'), cb.like(cb.lower(root.get("description")), term, '\\'), cb.like(cb.lower(root.get("category")), term, '\\'), cb.like(cb.lower(root.get("location")), term, '\\')));
            }
            if (from != null) predicates.add(cb.greaterThanOrEqualTo(root.get("eventDate"), from));
            if (to != null) predicates.add(cb.lessThanOrEqualTo(root.get("eventDate"), to));
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private String escape(String value) { return value.trim().toLowerCase(Locale.ROOT).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_"); }
    private void copy(ItemWriteRequest request, CampusItem item) {
        item.setItemName(request.itemName().trim()); item.setCategory(request.category().trim());
        item.setDescription(request.description().trim()); item.setEventDate(request.eventDate());
        item.setLocation(request.location().trim()); item.setIdentifyingDetails(request.identifyingDetails() == null ? null : request.identifyingDetails().trim());
    }
    private CampusItem find(String type, long id) {
        validateType(type);
        return type.equals("lost-items") ? lostItems.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lost report not found"))
                : foundItems.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Found report not found"));
    }
    private CampusItem save(String type, CampusItem item) { return type.equals("lost-items") ? lostItems.save((LostItem) item) : foundItems.save((FoundItem) item); }
    private void validateType(String type) { if (!type.equals("lost-items") && !type.equals("found-items")) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Report type not found"); }
    private void authorize(CampusItem item, String email, boolean admin) {
        if (!admin && (item.getOwner() == null || !item.getOwner().getEmail().equals(email))) throw new AccessDeniedException("You cannot manage this report");
    }
    private static class PathResource extends org.springframework.core.io.FileSystemResource {
        PathResource(java.nio.file.Path path) { super(path); }
    }
}
