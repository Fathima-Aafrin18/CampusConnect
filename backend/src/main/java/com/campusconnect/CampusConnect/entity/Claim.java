package com.campusconnect.CampusConnect.entity;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Index;

@Entity
@Table(name="claims", indexes={@Index(name="idx_claim_status_created", columnList="status,created_at"), @Index(name="idx_claim_found", columnList="found_item_id"), @Index(name="idx_claimant", columnList="claimant_user_id")})
public class Claim {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="found_item_id", nullable=false) private FoundItem foundItem;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="claimant_user_id", nullable=false) private User claimant;
    @Column(nullable=false, columnDefinition="TEXT") private String verificationDescription;
    @Column(length=512) private String proofPath;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private ClaimStatus status=ClaimStatus.PENDING;
    @Column(nullable=false, updatable=false) private Instant createdAt;
    private Instant reviewedAt;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="reviewer_user_id") private User reviewer;
    @Column(length=2000) private String adminRemarks;
    @PrePersist void onCreate(){createdAt=Instant.now();}
    public Long getId(){return id;} public FoundItem getFoundItem(){return foundItem;} public void setFoundItem(FoundItem v){foundItem=v;}
    public User getClaimant(){return claimant;} public void setClaimant(User v){claimant=v;}
    public String getVerificationDescription(){return verificationDescription;} public void setVerificationDescription(String v){verificationDescription=v;}
    public String getProofPath(){return proofPath;} public void setProofPath(String v){proofPath=v;}
    public ClaimStatus getStatus(){return status;} public void setStatus(ClaimStatus v){status=v;}
    public Instant getCreatedAt(){return createdAt;} public Instant getReviewedAt(){return reviewedAt;} public void setReviewedAt(Instant v){reviewedAt=v;}
    public User getReviewer(){return reviewer;} public void setReviewer(User v){reviewer=v;}
    public String getAdminRemarks(){return adminRemarks;} public void setAdminRemarks(String v){adminRemarks=v;}
}
