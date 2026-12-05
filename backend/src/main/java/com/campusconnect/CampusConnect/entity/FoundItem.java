package com.campusconnect.CampusConnect.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "found_items", indexes = {
        @Index(name = "idx_found_status_date", columnList = "report_status,event_date"),
        @Index(name = "idx_found_category", columnList = "category"),
        @Index(name = "idx_found_owner", columnList = "owner_user_id") })
public class FoundItem extends CampusItem { }
