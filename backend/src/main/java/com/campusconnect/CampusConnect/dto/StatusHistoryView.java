package com.campusconnect.CampusConnect.dto;

import java.time.Instant;
public record StatusHistoryView(Long id,String entityType,Long entityId,String oldStatus,String newStatus,Long actorId,Instant timestamp,String reason) { }
