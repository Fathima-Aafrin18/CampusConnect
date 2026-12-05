package com.campusconnect.CampusConnect.controller;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusconnect.CampusConnect.dto.NotificationView;
import com.campusconnect.CampusConnect.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;
    public NotificationController(NotificationService notifications){this.notifications=notifications;}
    @GetMapping public List<NotificationView> mine(@AuthenticationPrincipal Jwt principal){return notifications.mine(principal.getSubject());}
    @PutMapping("/{id}/read") public NotificationView read(@PathVariable long id,@AuthenticationPrincipal Jwt principal){return notifications.markRead(id,principal.getSubject());}
}
