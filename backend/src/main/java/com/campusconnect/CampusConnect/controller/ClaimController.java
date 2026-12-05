package com.campusconnect.CampusConnect.controller;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import com.campusconnect.CampusConnect.dto.ClaimRequest;
import com.campusconnect.CampusConnect.dto.ClaimView;
import com.campusconnect.CampusConnect.dto.ReviewRequest;
import com.campusconnect.CampusConnect.service.ClaimService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ClaimController {
    private final ClaimService claims;
    public ClaimController(ClaimService claims){this.claims=claims;}

    @PostMapping(value="/found-items/{id}/claims", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClaimView> submit(@PathVariable long id,@AuthenticationPrincipal Jwt principal,
            @Valid @RequestPart("claim") ClaimRequest request,@RequestPart(value="proof",required=false) MultipartFile proof){
        return ResponseEntity.status(201).body(claims.submit(id,principal.getSubject(),request,proof));
    }
    @GetMapping("/claims/my") public List<ClaimView> mine(@AuthenticationPrincipal Jwt principal){return claims.mine(principal.getSubject());}
    @GetMapping("/admin/claims") public List<ClaimView> all(){return claims.all();}
    @PostMapping("/admin/claims/{id}/approve") public ClaimView approve(@PathVariable long id,@AuthenticationPrincipal Jwt principal,@Valid @RequestBody(required=false) ReviewRequest request){return claims.review(id,principal.getSubject(),"APPROVED",request==null?null:request.remarks());}
    @PostMapping("/admin/claims/{id}/reject") public ClaimView reject(@PathVariable long id,@AuthenticationPrincipal Jwt principal,@Valid @RequestBody(required=false) ReviewRequest request){return claims.review(id,principal.getSubject(),"REJECTED",request==null?null:request.remarks());}
    @PostMapping("/admin/claims/{id}/under-review") public ClaimView underReview(@PathVariable long id,@AuthenticationPrincipal Jwt principal,@Valid @RequestBody(required=false) ReviewRequest request){return claims.review(id,principal.getSubject(),"UNDER_REVIEW",request==null?null:request.remarks());}
    @GetMapping("/claims/{id}/proof") public ResponseEntity<Resource> proof(@PathVariable long id,@AuthenticationPrincipal Jwt principal){
        Resource proof=claims.proof(id,principal.getSubject(),"ADMIN".equals(principal.getClaimAsString("role")));
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).cacheControl(CacheControl.noStore())
                .header("Content-Disposition","attachment; filename=claim-proof").header("X-Content-Type-Options","nosniff").body(proof);
    }
}
