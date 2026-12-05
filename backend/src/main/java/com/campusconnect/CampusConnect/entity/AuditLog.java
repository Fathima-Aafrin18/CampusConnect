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
@Table(name="audit_logs", indexes={@Index(name="idx_audit_time",columnList="occurred_at"),@Index(name="idx_audit_actor_action",columnList="actor_user_id,action")})
public class AuditLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="actor_user_id") private User actor;
    @Column(nullable=false,length=60) private String action;
    @Column(nullable=false,length=60) private String entityType;
    private Long entityId;
    @Column(length=2000) private String details;
    @Column(length=64) private String remoteAddress;
    @Column(nullable=false,updatable=false) private Instant occurredAt;
    @PrePersist void onCreate(){occurredAt=Instant.now();}
    public Long getId(){return id;} public User getActor(){return actor;} public void setActor(User v){actor=v;}
    public String getAction(){return action;} public void setAction(String v){action=v;} public String getEntityType(){return entityType;} public void setEntityType(String v){entityType=v;}
    public Long getEntityId(){return entityId;} public void setEntityId(Long v){entityId=v;} public String getDetails(){return details;} public void setDetails(String v){details=v;}
    public String getRemoteAddress(){return remoteAddress;} public void setRemoteAddress(String v){remoteAddress=v;} public Instant getOccurredAt(){return occurredAt;}
}
