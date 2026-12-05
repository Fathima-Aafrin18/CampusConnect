package com.campusconnect.CampusConnect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.entity.UserRole;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRoleAndStatus(UserRole role, com.campusconnect.CampusConnect.entity.AccountStatus status);
}
