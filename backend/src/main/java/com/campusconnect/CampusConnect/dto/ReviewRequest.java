package com.campusconnect.CampusConnect.dto;

import jakarta.validation.constraints.Size;

public record ReviewRequest(@Size(max=2000) String remarks) { }
