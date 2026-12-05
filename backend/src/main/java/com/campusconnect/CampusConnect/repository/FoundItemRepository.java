package com.campusconnect.CampusConnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.campusconnect.CampusConnect.entity.FoundItem;
import com.campusconnect.CampusConnect.entity.ReportStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;

public interface FoundItemRepository extends JpaRepository<FoundItem, Long>, JpaSpecificationExecutor<FoundItem> {
    List<FoundItem> findByReportStatusIn(Collection<ReportStatus> statuses);
    long countByReportStatus(ReportStatus status);
    long countByOwner_Email(String email);
    List<FoundItem> findTop8ByOrderByCreatedAtDesc();
    @Query(value="SELECT category, COUNT(*) FROM found_items GROUP BY category ORDER BY category",nativeQuery=true) List<Object[]> categoryCounts();
    @Query(value="SELECT DATE_FORMAT(created_at,'%Y-%m') AS month, COUNT(*) FROM found_items WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH) GROUP BY month ORDER BY month",nativeQuery=true) List<Object[]> monthlyCounts();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from FoundItem f where f.id = :id")
    java.util.Optional<FoundItem> findByIdForUpdate(@Param("id") Long id);
}
