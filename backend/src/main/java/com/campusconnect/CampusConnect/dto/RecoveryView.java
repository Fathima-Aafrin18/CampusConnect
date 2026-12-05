package com.campusconnect.CampusConnect.dto;

import java.time.Instant;

public record RecoveryView(Long id, Long foundItemId, Long claimId, String status,
        String confirmedBy, String remarks, Instant recoveredAt) { }
