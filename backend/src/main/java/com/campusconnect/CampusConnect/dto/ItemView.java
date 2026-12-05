package com.campusconnect.CampusConnect.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.campusconnect.CampusConnect.entity.CampusItem;

public record ItemView(Long id, String itemName, String category, String description,
        LocalDate eventDate, String location, String photoUrl, String reportStatus,
        Instant createdAt, Instant updatedAt, boolean canClaim) {
    public static ItemView publicView(CampusItem item, String type) {
        return new ItemView(item.getId(), item.getItemName(), item.getCategory(), item.getDescription(),
                item.getEventDate(), item.getLocation(), item.getPhotoPath() == null ? null : "/api/" + type + "/" + item.getId() + "/photo",
                item.getReportStatus().name(), item.getCreatedAt(), item.getUpdatedAt(), type.equals("found-items"));
    }
}
