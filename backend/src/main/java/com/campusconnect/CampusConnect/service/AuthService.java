package com.campusconnect.CampusConnect.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.campusconnect.CampusConnect.dto.AuthResponse;
import com.campusconnect.CampusConnect.dto.LoginRequest;
import com.campusconnect.CampusConnect.dto.RegisterRequest;
import com.campusconnect.CampusConnect.entity.AccountStatus;
import com.campusconnect.CampusConnect.entity.Student;
import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.entity.UserRole;
import com.campusconnect.CampusConnect.repository.StudentRepository;
import com.campusconnect.CampusConnect.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository users;
    private final StudentRepository students;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final long tokenMinutes;
    private final AuditService audit;
    private final NotificationService notifications;

    public AuthService(UserRepository users, StudentRepository students, PasswordEncoder passwords,
            AuthenticationManager authenticationManager, JwtEncoder jwtEncoder,
            @Value("${campusconnect.jwt.expiration-minutes:60}") long tokenMinutes,
            AuditService audit, NotificationService notifications) {
        this.users = users;
        this.students = students;
        this.passwords = passwords;
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.tokenMinutes = tokenMinutes;
        this.audit = audit;
        this.notifications = notifications;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmail(email) || students.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        if (students.existsByRegisterNumber(request.registerNumber().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Register number already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwords.encode(request.password()));
        user.setRole(UserRole.STUDENT);
        user.setStatus(AccountStatus.ACTIVE);
        users.save(user);

        Student profile = new Student();
        profile.setName(request.fullName().trim());
        profile.setEmail(email);
        profile.setDepartment(request.department().trim());
        profile.setRegisterNumber(request.registerNumber().trim());
        profile.setUser(user);
        students.save(profile);
        audit.record(email,"STUDENT_REGISTERED","User",user.getId(),"Student account registered",null);
        audit.recordStatus(email,"StudentProfile",profile.getId(),null,"ACTIVE","Initial registration");
        notifications.send(email,"REGISTRATION","Welcome to CampusConnect","Your student account is ready. You can now report and track lost or found items.");
        return issue(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (AuthenticationException exception) {
            audit.record(null,"LOGIN_FAILED","User",null,"Authentication rejected",null);
            throw exception;
        }
        User user = users.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        audit.record(email,"LOGIN_SUCCESS","User",user.getId(),"Successful login",null);
        return issue(user);
    }

    @Transactional
    public void logout(String email) {
        User user = users.findByEmail(email).orElseThrow();
        user.invalidateTokens();
        audit.record(email,"LOGOUT","User",user.getId(),"Session tokens invalidated",null);
    }

    @Transactional(readOnly = true)
    public AuthResponse.UserView currentUser(String email) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
        return view(user);
    }

    private AuthResponse issue(User user) {
        Instant now = Instant.now();
        Instant expires = now.plus(tokenMinutes, ChronoUnit.MINUTES);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("campusconnect")
                .issuedAt(now)
                .expiresAt(expires)
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .claim("ver", user.getTokenVersion())
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AuthResponse(token, "Bearer", expires, view(user));
    }

    private AuthResponse.UserView view(User user) {
        return new AuthResponse.UserView(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name());
    }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(); }
}
