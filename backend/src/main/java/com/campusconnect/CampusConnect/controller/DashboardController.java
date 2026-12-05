package com.campusconnect.CampusConnect.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusconnect.CampusConnect.dto.AdminDashboardView;
import com.campusconnect.CampusConnect.dto.StudentDashboardView;
import com.campusconnect.CampusConnect.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboards;
    public DashboardController(DashboardService dashboards){this.dashboards=dashboards;}
    @GetMapping("/student") public StudentDashboardView student(@AuthenticationPrincipal Jwt principal){return dashboards.student(principal.getSubject());}
    @GetMapping("/admin") public AdminDashboardView admin(){return dashboards.admin();}
    @GetMapping("/admin/statistics") public AdminDashboardView statistics(){return dashboards.admin();}
}
