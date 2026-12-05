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
import jakarta.persistence.OneToOne;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Index;

@Entity
@Table(name="recoveries", indexes=@Index(name="idx_recovery_status", columnList="status"))
public class Recovery {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="found_item_id", nullable=false, unique=true) private FoundItem foundItem;
    @OneToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="claim_id", nullable=false, unique=true) private Claim claim;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=24) private RecoveryStatus status=RecoveryStatus.RECOVERY_PENDING;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="confirmed_by_user_id") private User confirmedBy;
    @Column(length=2000) private String remarks;
    private Instant recoveredAt;
    public Long getId(){return id;} public FoundItem getFoundItem(){return foundItem;} public void setFoundItem(FoundItem v){foundItem=v;}
    public Claim getClaim(){return claim;} public void setClaim(Claim v){claim=v;}
    public RecoveryStatus getStatus(){return status;} public void setStatus(RecoveryStatus v){status=v;}
    public User getConfirmedBy(){return confirmedBy;} public void setConfirmedBy(User v){confirmedBy=v;}
    public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;}
    public Instant getRecoveredAt(){return recoveredAt;} public void setRecoveredAt(Instant v){recoveredAt=v;}
}
