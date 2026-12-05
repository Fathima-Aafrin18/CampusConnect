package com.campusconnect.CampusConnect.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnect.CampusConnect.dto.AuditLogView;
import com.campusconnect.CampusConnect.dto.StatusHistoryView;
import com.campusconnect.CampusConnect.entity.AuditLog;
import com.campusconnect.CampusConnect.entity.StatusHistory;
import com.campusconnect.CampusConnect.repository.AuditLogRepository;
import com.campusconnect.CampusConnect.repository.StatusHistoryRepository;
import com.campusconnect.CampusConnect.repository.UserRepository;

@Service
public class AuditService {
    private final AuditLogRepository auditLogs;
    private final StatusHistoryRepository history;
    private final UserRepository users;
    public AuditService(AuditLogRepository auditLogs,StatusHistoryRepository history,UserRepository users){this.auditLogs=auditLogs;this.history=history;this.users=users;}

    @Transactional
    public void record(String actorEmail,String action,String entityType,Long entityId,String details,String remoteAddress){
        AuditLog row=new AuditLog();
        if(actorEmail!=null) users.findByEmail(actorEmail).ifPresent(row::setActor);
        row.setAction(action);row.setEntityType(entityType);row.setEntityId(entityId);
        row.setDetails(safe(details,2000));row.setRemoteAddress(safe(remoteAddress,64));auditLogs.save(row);
    }
    @Transactional
    public void recordStatus(String actorEmail,String entityType,Long entityId,String oldStatus,String newStatus,String reason){
        if(java.util.Objects.equals(oldStatus,newStatus))return;
        StatusHistory row=new StatusHistory();row.setEntityType(entityType);row.setEntityId(entityId);row.setOldStatus(oldStatus);row.setNewStatus(newStatus);
        if(actorEmail!=null)users.findByEmail(actorEmail).ifPresent(row::setActor);
        row.setReason(safe(reason,1000));history.save(row);
    }
    @Transactional(readOnly=true)
    public List<AuditLogView> logs(){return auditLogs.findTop500ByOrderByOccurredAtDesc().stream().map(a->new AuditLogView(a.getId(),a.getActor()==null?null:a.getActor().getId(),a.getActor()==null?null:a.getActor().getFullName(),a.getAction(),a.getEntityType(),a.getEntityId(),a.getOccurredAt(),a.getDetails(),a.getRemoteAddress())).toList();}
    @Transactional(readOnly=true)
    public List<StatusHistoryView> history(String entityType,Long entityId){return history.findByEntityTypeAndEntityIdOrderByOccurredAtAsc(entityType,entityId).stream().map(h->new StatusHistoryView(h.getId(),h.getEntityType(),h.getEntityId(),h.getOldStatus(),h.getNewStatus(),h.getActor()==null?null:h.getActor().getId(),h.getOccurredAt(),h.getReason())).toList();}
    private String safe(String value,int max){if(value==null)return null;String cleaned=value.replaceAll("[\\r\\n\\t]"," ").trim();return cleaned.length()>max?cleaned.substring(0,max):cleaned;}
}
