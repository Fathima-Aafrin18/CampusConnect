package com.campusconnect.CampusConnect.dto;

import java.util.List;
public record StudentDashboardView(long myLostReports,long myFoundReports,long potentialMatches,
        long pendingClaims,long approvedClaims,long recoveredItems,List<NotificationView> recentActivity) { }
