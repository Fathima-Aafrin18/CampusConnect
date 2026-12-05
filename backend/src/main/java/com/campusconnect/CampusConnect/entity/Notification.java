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
@Table(name="notifications", indexes=@Index(name="idx_notification_user_read", columnList="recipient_user_id,read_at"))
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="recipient_user_id",nullable=false) private User recipient;
    @Column(nullable=false,length=40) private String type;
    @Column(nullable=false,length=160) private String title;
    @Column(nullable=false,length=1000) private String message;
    @Column(nullable=false,length=20) private String deliveryStatus="NOT_CONFIGURED";
    @Column(nullable=false,updatable=false) private Instant createdAt;
    private Instant readAt;
    @PrePersist void onCreate(){createdAt=Instant.now();}
    public Long getId(){return id;} public User getRecipient(){return recipient;} public void setRecipient(User v){recipient=v;}
    public String getType(){return type;} public void setType(String v){type=v;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getMessage(){return message;} public void setMessage(String v){message=v;} public String getDeliveryStatus(){return deliveryStatus;} public void setDeliveryStatus(String v){deliveryStatus=v;}
    public Instant getCreatedAt(){return createdAt;} public Instant getReadAt(){return readAt;} public void setReadAt(Instant v){readAt=v;}
}
