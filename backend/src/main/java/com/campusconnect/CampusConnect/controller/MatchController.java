package com.campusconnect.CampusConnect.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campusconnect.CampusConnect.dto.MatchView;
import com.campusconnect.CampusConnect.service.MatchingService;

@RestController
@RequestMapping("/api")
public class MatchController {
    private final MatchingService matches;
    public MatchController(MatchingService matches) { this.matches = matches; }

    @GetMapping("/matches/my")
    public List<MatchView> my(@AuthenticationPrincipal Jwt principal) { return matches.mine(principal.getSubject()); }

    @GetMapping("/admin/matches")
    public List<MatchView> all() { return matches.all(); }

    @GetMapping("/matches/{id}")
    public MatchView get(@PathVariable long id, @AuthenticationPrincipal Jwt principal) {
        return matches.get(id, principal.getSubject(), "ADMIN".equals(principal.getClaimAsString("role")));
    }
}
