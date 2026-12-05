package com.campusconnect.CampusConnect.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.campusconnect.CampusConnect.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog,Long> {
    List<AuditLog> findTop500ByOrderByOccurredAtDesc();
}
