package com.campusconnect.CampusConnect.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.campusconnect.CampusConnect.dto.AccountStatusRequest;
import com.campusconnect.CampusConnect.dto.UserAdminView;
import com.campusconnect.CampusConnect.entity.AccountStatus;
import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.repository.UserRepository;

@Service
public class AdminService {
    private final UserRepository users; private final AuditService audit; private final NotificationService notifications;
    public AdminService(UserRepository users,AuditService audit,NotificationService notifications){this.users=users;this.audit=audit;this.notifications=notifications;}
    @Transactional(readOnly=true) public List<UserAdminView> users(){return users.findAll().stream().map(this::view).toList();}
    @Transactional public UserAdminView setStatus(long id,String adminEmail,AccountStatusRequest request){
        User target=users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        if(target.getEmail().equals(adminEmail)&&request.status()==AccountStatus.DISABLED)throw new ResponseStatusException(HttpStatus.CONFLICT,"You cannot deactivate your own account");
        AccountStatus previous=target.getStatus();target.setStatus(request.status());if(request.status()==AccountStatus.DISABLED)target.invalidateTokens();
        audit.record(adminEmail,"USER_STATUS_CHANGED","User",target.getId(),"Account status changed to "+request.status(),null);
        audit.recordStatus(adminEmail,"User",target.getId(),previous.name(),request.status().name(),"Administrative account action");
        notifications.send(target.getEmail(),"ACCOUNT_STATUS","Account status updated",request.status()==AccountStatus.ACTIVE?"Your CampusConnect account is active again.":"Your CampusConnect account has been disabled. Contact a campus administrator for help.");
        return view(target);
    }
    private UserAdminView view(User user){return new UserAdminView(user.getId(),user.getFullName(),user.getEmail(),user.getRole().name(),user.getStatus().name(),user.getCreatedAt(),user.getUpdatedAt());}
}
