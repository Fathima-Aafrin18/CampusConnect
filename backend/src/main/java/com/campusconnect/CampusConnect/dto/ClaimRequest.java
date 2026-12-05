package com.campusconnect.CampusConnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClaimRequest(@NotBlank @Size(max=5000) String verificationDescription) { }
