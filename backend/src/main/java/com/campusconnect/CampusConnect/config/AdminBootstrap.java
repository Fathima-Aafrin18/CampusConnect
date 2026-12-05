package com.campusconnect.CampusConnect.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.campusconnect.CampusConnect.entity.AccountStatus;
import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.entity.UserRole;
import com.campusconnect.CampusConnect.repository.UserRepository;
import com.campusconnect.CampusConnect.repository.StudentRepository;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private final UserRepository users;
    private final StudentRepository students;
    private final PasswordEncoder passwords;
    private final String email;
    private final String fullName;
    private final String password;

    public AdminBootstrap(UserRepository users, StudentRepository students, PasswordEncoder passwords,
            @Value("${campusconnect.bootstrap-admin.email:}") String email,
            @Value("${campusconnect.bootstrap-admin.full-name:}") String fullName,
            @Value("${campusconnect.bootstrap-admin.password:}") String password) {
        this.users = users;
        this.students = students;
        this.passwords = passwords;
        this.email = email.trim().toLowerCase();
        this.fullName = fullName.trim();
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) return;
        if (email.isBlank() || fullName.isBlank() || password.length() < 16) {
            throw new IllegalStateException("Admin bootstrap requires an email, full name, and password of at least 16 characters");
        }
        if (users.existsByEmail(email)) return;
        if (students.existsByEmail(email)) {
            throw new IllegalStateException("Bootstrap admin email matches a legacy student profile; choose a different admin email to preserve the existing account identity");
        }
        User admin = new User();
        admin.setEmail(email);
        admin.setFullName(fullName);
        admin.setPasswordHash(passwords.encode(password));
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(AccountStatus.ACTIVE);
        users.save(admin);
    }
}
