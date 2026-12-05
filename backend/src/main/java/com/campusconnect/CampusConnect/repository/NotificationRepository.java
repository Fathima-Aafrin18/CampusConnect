package com.campusconnect.CampusConnect.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.campusconnect.CampusConnect.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification,Long> {
    List<Notification> findByRecipient_EmailOrderByCreatedAtDesc(String email);
    Optional<Notification> findByIdAndRecipient_Email(Long id,String email);
    List<Notification> findTop8ByRecipient_EmailOrderByCreatedAtDesc(String email);
}
