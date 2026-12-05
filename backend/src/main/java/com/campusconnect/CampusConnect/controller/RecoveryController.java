package com.campusconnect.CampusConnect.controller;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusconnect.CampusConnect.dto.RecoveryView;
import com.campusconnect.CampusConnect.dto.ReviewRequest;
import com.campusconnect.CampusConnect.service.ClaimService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/recoveries")
public class RecoveryController {
    private final ClaimService claims;
    public RecoveryController(ClaimService claims){this.claims=claims;}
    @GetMapping public List<RecoveryView> list(){return claims.recoveries();}
    @PostMapping("/{id}/complete") public RecoveryView complete(@PathVariable long id,@AuthenticationPrincipal Jwt principal,@Valid @RequestBody(required=false) ReviewRequest request){
        return claims.completeRecovery(id,principal.getSubject(),request==null?null:request.remarks());
    }
}
