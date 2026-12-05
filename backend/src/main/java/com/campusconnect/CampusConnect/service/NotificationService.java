package com.campusconnect.CampusConnect.service;

import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.campusconnect.CampusConnect.dto.NotificationView;
import com.campusconnect.CampusConnect.entity.Notification;
import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.repository.NotificationRepository;
import com.campusconnect.CampusConnect.repository.UserRepository;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final UserRepository users;
    private final ObjectProvider<EmailNotificationService> emailService;
    public NotificationService(NotificationRepository notifications,UserRepository users,ObjectProvider<EmailNotificationService> emailService){this.notifications=notifications;this.users=users;this.emailService=emailService;}

    @Transactional
    public void send(String email,String type,String title,String message){
        User user=users.findByEmail(email).orElse(null);if(user==null)return;
        Notification row=new Notification();row.setRecipient(user);row.setType(type);row.setTitle(title);row.setMessage(message);
        EmailNotificationService sender=emailService.getIfAvailable();row.setDeliveryStatus(sender==null?"NOT_CONFIGURED":"QUEUED");
        Notification saved=notifications.save(row);
        if(sender!=null){Runnable dispatch=()->sender.send(saved.getId());if(TransactionSynchronizationManager.isSynchronizationActive())TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){@Override public void afterCommit(){dispatch.run();}});else dispatch.run();}
    }

    @Transactional(readOnly=true)
    public List<NotificationView> mine(String email){return notifications.findByRecipient_EmailOrderByCreatedAtDesc(email).stream().map(this::view).toList();}
    @Transactional
    public NotificationView markRead(long id,String email){Notification row=notifications.findByIdAndRecipient_Email(id,email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification not found"));if(row.getReadAt()==null)row.setReadAt(Instant.now());return view(row);}
    private NotificationView view(Notification n){return new NotificationView(n.getId(),n.getType(),n.getTitle(),n.getMessage(),n.getCreatedAt(),n.getReadAt(),n.getDeliveryStatus());}
}
