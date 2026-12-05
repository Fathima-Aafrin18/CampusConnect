package com.campusconnect.CampusConnect.controller;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusconnect.CampusConnect.dto.AccountStatusRequest;
import com.campusconnect.CampusConnect.dto.UserAdminView;
import com.campusconnect.CampusConnect.service.AdminService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final AdminService admin;
    public AdminUserController(AdminService admin){this.admin=admin;}
    @GetMapping public List<UserAdminView> users(){return admin.users();}
    @PutMapping("/{id}/status") public UserAdminView setStatus(@PathVariable long id,@AuthenticationPrincipal Jwt principal,@Valid @RequestBody AccountStatusRequest request){return admin.setStatus(id,principal.getSubject(),request);}
}
