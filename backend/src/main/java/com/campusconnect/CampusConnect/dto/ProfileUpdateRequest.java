package com.campusconnect.CampusConnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record ProfileUpdateRequest(@NotBlank @Size(max=120) String fullName,
        @NotBlank @Size(max=255) String department,
        @NotBlank @Size(min=5,max=20) String registerNumber) { }
