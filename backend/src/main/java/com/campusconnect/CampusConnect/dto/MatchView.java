package com.campusconnect.CampusConnect.dto;

import java.time.Instant;

public record MatchView(Long id, ItemView lostItem, ItemView foundItem, int score,
        String[] matchingReasons, Instant calculatedAt) { }
