package com.campusconnect.CampusConnect.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusconnect.CampusConnect.dto.ProfileUpdateRequest;
import com.campusconnect.CampusConnect.dto.ProfileView;
import com.campusconnect.CampusConnect.service.ProfileService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profiles;
    public ProfileController(ProfileService profiles){this.profiles=profiles;}
    @GetMapping public ProfileView get(@AuthenticationPrincipal Jwt token){return profiles.get(token.getSubject());}
    @PutMapping public ProfileView update(@AuthenticationPrincipal Jwt token,@Valid @RequestBody ProfileUpdateRequest request){return profiles.update(token.getSubject(),request);}
}
