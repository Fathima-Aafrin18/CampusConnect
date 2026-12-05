package com.campusconnect.CampusConnect.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "lost_items", indexes = {
        @Index(name = "idx_lost_status_date", columnList = "report_status,event_date"),
        @Index(name = "idx_lost_category", columnList = "category"),
        @Index(name = "idx_lost_owner", columnList = "owner_user_id") })
public class LostItem extends CampusItem { }
