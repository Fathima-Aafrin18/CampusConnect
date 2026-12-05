package com.campusconnect.CampusConnect.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ItemWriteRequest(
        @NotBlank @Size(max = 120) String itemName,
        @NotBlank @Size(max = 60) String category,
        @NotBlank @Size(max = 5000) String description,
        @NotNull LocalDate eventDate,
        @NotBlank @Size(max = 255) String location,
        @Size(max = 3000) String identifyingDetails) { }
