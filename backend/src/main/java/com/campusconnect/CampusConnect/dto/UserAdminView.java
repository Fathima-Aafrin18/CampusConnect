package com.campusconnect.CampusConnect.dto;

import java.time.Instant;
public record UserAdminView(Long id,String fullName,String email,String role,String status,Instant createdAt,Instant updatedAt) { }
