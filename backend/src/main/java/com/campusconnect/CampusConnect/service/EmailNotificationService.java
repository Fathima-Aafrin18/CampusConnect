package com.campusconnect.CampusConnect.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnect.CampusConnect.entity.Notification;
import com.campusconnect.CampusConnect.repository.NotificationRepository;

@Service
@ConditionalOnProperty(name="campusconnect.smtp.enabled",havingValue="true")
public class EmailNotificationService {
    private static final Logger log=LoggerFactory.getLogger(EmailNotificationService.class);
    private final JavaMailSender mail;
    private final NotificationRepository notifications;
    public EmailNotificationService(JavaMailSender mail,NotificationRepository notifications){this.mail=mail;this.notifications=notifications;}

    @Async
    @Transactional
    public void send(Long notificationId){
        Notification notification=notifications.findById(notificationId).orElse(null);if(notification==null)return;
        try{
            SimpleMailMessage message=new SimpleMailMessage();message.setTo(notification.getRecipient().getEmail());
            message.setSubject("CampusConnect: "+notification.getTitle());
            message.setText("Hello "+notification.getRecipient().getFullName()+",\n\n"+notification.getMessage()+"\n\nSign in to CampusConnect to view details.");
            mail.send(message);notification.setDeliveryStatus("SENT");
        }catch(Exception exception){notification.setDeliveryStatus("FAILED");log.warn("Notification email delivery failed for notification {}",notificationId);}
    }
}
