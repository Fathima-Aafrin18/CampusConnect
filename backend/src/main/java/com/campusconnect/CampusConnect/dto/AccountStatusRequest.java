package com.campusconnect.CampusConnect.dto;

import jakarta.validation.constraints.NotNull;
import com.campusconnect.CampusConnect.entity.AccountStatus;
public record AccountStatusRequest(@NotNull AccountStatus status) { }
