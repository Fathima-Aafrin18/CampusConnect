package com.campusconnect.CampusConnect.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.campusconnect.CampusConnect.entity.Recovery;
import com.campusconnect.CampusConnect.entity.RecoveryStatus;

public interface RecoveryRepository extends JpaRepository<Recovery, Long> {
    boolean existsByFoundItem_Id(Long foundItemId);
    List<Recovery> findByStatusOrderByRecoveredAtDesc(RecoveryStatus status);
    List<Recovery> findAllByOrderByIdDesc();
    long countByStatus(RecoveryStatus status);
    long countByClaim_Claimant_EmailAndStatus(String email,RecoveryStatus status);
}
