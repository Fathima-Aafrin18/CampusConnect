package com.campusconnect.CampusConnect.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.campusconnect.CampusConnect.entity.StatusHistory;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory,Long> {
    List<StatusHistory> findByEntityTypeAndEntityIdOrderByOccurredAtAsc(String entityType,Long entityId);
}
