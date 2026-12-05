package com.campusconnect.CampusConnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import com.campusconnect.CampusConnect.entity.FoundItem;
import com.campusconnect.CampusConnect.entity.ItemMatch;
import com.campusconnect.CampusConnect.entity.LostItem;
import com.campusconnect.CampusConnect.entity.ReportStatus;
import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.repository.FoundItemRepository;
import com.campusconnect.CampusConnect.repository.ItemMatchRepository;
import com.campusconnect.CampusConnect.repository.LostItemRepository;

class MatchingServiceTest {
    private final LostItemRepository lostItems = mock(LostItemRepository.class);
    private final FoundItemRepository foundItems = mock(FoundItemRepository.class);
    private final ItemMatchRepository matches = mock(ItemMatchRepository.class);
    private final MatchingService service = new MatchingService(lostItems, foundItems, matches,
            mock(AuditService.class), mock(NotificationService.class));

    @Test
    void combinesCategoryNameLocationAndDateScoresToOneHundred() {
        LostItem lost = lostItem("Black wallet", "Accessories", "Library", LocalDate.of(2026, 11, 2));
        FoundItem found = foundItem("Black wallet", "Accessories", "Library", LocalDate.of(2026, 11, 8));
        prepare(lost, found);
        when(matches.countByFoundItem_Id(2L)).thenReturn(1L);

        service.recalculateForLost(1L);

        ArgumentCaptor<ItemMatch> saved = ArgumentCaptor.forClass(ItemMatch.class);
        verify(matches).save(saved.capture());
        assertEquals(100, saved.getValue().getScore());
        assertTrue(saved.getValue().getMatchingReasons().contains("Category matches (+40)"));
        assertEquals(ReportStatus.MATCHED, lost.getReportStatus());
        assertEquals(ReportStatus.MATCHED, found.getReportStatus());
    }

    @Test
    void leavesBelowThresholdPairUnmatched() {
        LostItem lost = lostItem("Key", "Keys", "Science Block", LocalDate.of(2026, 10, 1));
        FoundItem found = foundItem("Notebook", "Keys", "Library", LocalDate.of(2026, 10, 20));
        prepare(lost, found);

        service.recalculateForLost(1L);

        verify(matches, never()).save(any(ItemMatch.class));
        assertEquals(ReportStatus.OPEN, lost.getReportStatus());
        assertEquals(ReportStatus.OPEN, found.getReportStatus());
    }

    private void prepare(LostItem lost, FoundItem found) {
        ReflectionTestUtils.setField(lost, "id", 1L);
        ReflectionTestUtils.setField(found, "id", 2L);
        User lostOwner = new User();
        lostOwner.setEmail("lost@example.edu");
        User foundOwner = new User();
        foundOwner.setEmail("found@example.edu");
        lost.setOwner(lostOwner);
        found.setOwner(foundOwner);
        when(lostItems.findById(1L)).thenReturn(Optional.of(lost));
        when(foundItems.findByReportStatusIn(anyCollection())).thenReturn(List.of(found));
        when(matches.findByLostItem_Id(1L)).thenReturn(List.of());
        when(matches.findByLostItem_IdAndFoundItem_Id(anyLong(), anyLong())).thenReturn(Optional.empty());
    }

    private LostItem lostItem(String name, String category, String location, LocalDate date) {
        LostItem item = new LostItem();
        item.setItemName(name);
        item.setCategory(category);
        item.setLocation(location);
        item.setEventDate(date);
        item.setReportStatus(ReportStatus.OPEN);
        return item;
    }

    private FoundItem foundItem(String name, String category, String location, LocalDate date) {
        FoundItem item = new FoundItem();
        item.setItemName(name);
        item.setCategory(category);
        item.setLocation(location);
        item.setEventDate(date);
        item.setReportStatus(ReportStatus.OPEN);
        return item;
    }
}
