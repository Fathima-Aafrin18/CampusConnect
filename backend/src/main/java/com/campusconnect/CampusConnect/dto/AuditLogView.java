package com.campusconnect.CampusConnect.dto;

import java.time.Instant;
public record AuditLogView(Long id,Long userId,String userName,String action,String entityType,Long entityId,Instant timestamp,String details,String remoteAddress) { }
