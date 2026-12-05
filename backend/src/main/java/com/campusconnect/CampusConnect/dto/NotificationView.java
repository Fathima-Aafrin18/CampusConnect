package com.campusconnect.CampusConnect.dto;

import java.time.Instant;
public record NotificationView(Long id,String type,String title,String message,Instant createdAt,Instant readAt,String deliveryStatus) { }
