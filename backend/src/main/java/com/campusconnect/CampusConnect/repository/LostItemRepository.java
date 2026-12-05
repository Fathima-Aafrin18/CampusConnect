package com.campusconnect.CampusConnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.campusconnect.CampusConnect.entity.LostItem;
import com.campusconnect.CampusConnect.entity.ReportStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

public interface LostItemRepository extends JpaRepository<LostItem, Long>, JpaSpecificationExecutor<LostItem> {
    List<LostItem> findByReportStatusIn(Collection<ReportStatus> statuses);
    long countByReportStatus(ReportStatus status);
    long countByOwner_Email(String email);
    List<LostItem> findTop8ByOrderByCreatedAtDesc();
    @Query(value="SELECT category, COUNT(*) FROM lost_items GROUP BY category ORDER BY category",nativeQuery=true) List<Object[]> categoryCounts();
    @Query(value="SELECT DATE_FORMAT(created_at,'%Y-%m') AS month, COUNT(*) FROM lost_items WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH) GROUP BY month ORDER BY month",nativeQuery=true) List<Object[]> monthlyCounts();
}
