package com.campusconnect.CampusConnect.dto;

import java.time.Instant;

public record ClaimView(Long id, Long foundItemId, Long claimantId, String claimantName,
        String verificationDescription, String status, Instant createdAt, Instant reviewedAt,
        String reviewerName, String adminRemarks, String proofUrl) { }
