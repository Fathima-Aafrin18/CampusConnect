package com.campusconnect.CampusConnect.entity;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name="status_history", indexes=@Index(name="idx_history_entity_time",columnList="entity_type,entity_id,occurred_at"))
public class StatusHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=40) private String entityType;
    @Column(nullable=false) private Long entityId;
    @Column(length=30) private String oldStatus;
    @Column(nullable=false,length=30) private String newStatus;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="actor_user_id") private User actor;
    @Column(length=1000) private String reason;
    @Column(nullable=false,updatable=false) private Instant occurredAt;
    @PrePersist void onCreate(){occurredAt=Instant.now();}
    public Long getId(){return id;} public String getEntityType(){return entityType;} public void setEntityType(String v){entityType=v;}
    public Long getEntityId(){return entityId;} public void setEntityId(Long v){entityId=v;} public String getOldStatus(){return oldStatus;} public void setOldStatus(String v){oldStatus=v;}
    public String getNewStatus(){return newStatus;} public void setNewStatus(String v){newStatus=v;} public User getActor(){return actor;} public void setActor(User v){actor=v;}
    public String getReason(){return reason;} public void setReason(String v){reason=v;} public Instant getOccurredAt(){return occurredAt;}
}
