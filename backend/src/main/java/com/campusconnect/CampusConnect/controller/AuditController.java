package com.campusconnect.CampusConnect.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusconnect.CampusConnect.dto.AuditLogView;
import com.campusconnect.CampusConnect.dto.StatusHistoryView;
import com.campusconnect.CampusConnect.service.AuditService;

@RestController
@RequestMapping("/api/admin")
public class AuditController {
    private final AuditService audit;
    public AuditController(AuditService audit){this.audit=audit;}
    @GetMapping("/audit-logs") public List<AuditLogView> logs(){return audit.logs();}
    @GetMapping("/status-history/{entityType}/{entityId}") public List<StatusHistoryView> history(@PathVariable String entityType,@PathVariable Long entityId){return audit.history(entityType,entityId);}
}
