package com.campusconnect.CampusConnect.dto;

import java.util.List;
import java.util.Map;
public record AdminDashboardView(Map<String,Long> statistics,List<CategoryCount> reportCategories,
        Map<String,Long> claimStatuses,List<MonthlyReportCount> monthlyReports,List<AuditLogView> recentActivity,
        List<ClaimView> pendingClaims,List<ItemView> recentLostReports,List<ItemView> recentFoundReports) {
    public record CategoryCount(String category,long lost,long found) { }
    public record MonthlyReportCount(String month,long lost,long found) { }
}
