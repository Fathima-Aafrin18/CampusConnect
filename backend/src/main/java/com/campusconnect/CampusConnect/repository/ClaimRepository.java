package com.campusconnect.CampusConnect.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.campusconnect.CampusConnect.entity.Claim;
import com.campusconnect.CampusConnect.entity.ClaimStatus;
import jakarta.persistence.LockModeType;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByClaimant_EmailOrderByCreatedAtDesc(String email);
    List<Claim> findAllByOrderByCreatedAtDesc();
    boolean existsByFoundItem_IdAndClaimant_EmailAndStatusIn(Long foundItemId, String email, List<ClaimStatus> statuses);
    long countByFoundItem_IdAndStatus(Long foundItemId, ClaimStatus status);
    long countByStatus(ClaimStatus status);
    long countByClaimant_EmailAndStatus(String email,ClaimStatus status);
    List<Claim> findTop8ByStatusOrderByCreatedAtAsc(ClaimStatus status);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Claim c where c.id = :id") Optional<Claim> findByIdForUpdate(@Param("id") Long id);
}
