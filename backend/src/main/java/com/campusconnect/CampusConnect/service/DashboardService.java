package com.campusconnect.CampusConnect.service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnect.CampusConnect.dto.AdminDashboardView;
import com.campusconnect.CampusConnect.dto.ClaimView;
import com.campusconnect.CampusConnect.dto.ItemView;
import com.campusconnect.CampusConnect.dto.NotificationView;
import com.campusconnect.CampusConnect.dto.StudentDashboardView;
import com.campusconnect.CampusConnect.entity.ClaimStatus;
import com.campusconnect.CampusConnect.entity.RecoveryStatus;
import com.campusconnect.CampusConnect.entity.ReportStatus;
import com.campusconnect.CampusConnect.repository.ClaimRepository;
import com.campusconnect.CampusConnect.repository.FoundItemRepository;
import com.campusconnect.CampusConnect.repository.ItemMatchRepository;
import com.campusconnect.CampusConnect.repository.LostItemRepository;
import com.campusconnect.CampusConnect.repository.NotificationRepository;
import com.campusconnect.CampusConnect.repository.RecoveryRepository;
import com.campusconnect.CampusConnect.repository.StudentRepository;

@Service
public class DashboardService {
    private final StudentRepository students; private final LostItemRepository lost; private final FoundItemRepository found;
    private final ClaimRepository claims; private final RecoveryRepository recoveries; private final ItemMatchRepository matches;
    private final AuditService audit; private final NotificationRepository notifications;
    public DashboardService(StudentRepository students,LostItemRepository lost,FoundItemRepository found,ClaimRepository claims,
            RecoveryRepository recoveries,ItemMatchRepository matches,AuditService audit,NotificationRepository notifications){
        this.students=students;this.lost=lost;this.found=found;this.claims=claims;this.recoveries=recoveries;this.matches=matches;this.audit=audit;this.notifications=notifications;
    }
    @Transactional(readOnly=true)
    public AdminDashboardView admin(){
        Map<String,Long> stats=new LinkedHashMap<>();
        stats.put("totalStudents",students.count()); stats.put("totalLostReports",lost.count()); stats.put("totalFoundReports",found.count());
        stats.put("openReports",lost.countByReportStatus(ReportStatus.OPEN)+found.countByReportStatus(ReportStatus.OPEN));
        stats.put("pendingClaims",claims.countByStatus(ClaimStatus.PENDING)); stats.put("approvedClaims",claims.countByStatus(ClaimStatus.APPROVED));
        stats.put("rejectedClaims",claims.countByStatus(ClaimStatus.REJECTED)); stats.put("recoveredItems",recoveries.countByStatus(RecoveryStatus.RECOVERED));
        Map<String,long[]> category=new TreeMap<>();
        for(Object[] row:lost.categoryCounts())category.computeIfAbsent(String.valueOf(row[0]),k->new long[2])[0]=((Number)row[1]).longValue();
        for(Object[] row:found.categoryCounts())category.computeIfAbsent(String.valueOf(row[0]),k->new long[2])[1]=((Number)row[1]).longValue();
        List<AdminDashboardView.CategoryCount> categories=category.entrySet().stream().map(e->new AdminDashboardView.CategoryCount(e.getKey(),e.getValue()[0],e.getValue()[1])).toList();
        Map<String,Long> lostMonths=monthMap(lost.monthlyCounts()),foundMonths=monthMap(found.monthlyCounts());
        YearMonth current=YearMonth.now(); List<AdminDashboardView.MonthlyReportCount> months=new ArrayList<>();
        for(int i=11;i>=0;i--){String key=current.minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM"));months.add(new AdminDashboardView.MonthlyReportCount(key,lostMonths.getOrDefault(key,0L),foundMonths.getOrDefault(key,0L)));}
        Map<String,Long> claimStatuses=new LinkedHashMap<>(); for(ClaimStatus status:ClaimStatus.values())claimStatuses.put(status.name(),claims.countByStatus(status));
        List<ClaimView> pending=claims.findTop8ByStatusOrderByCreatedAtAsc(ClaimStatus.PENDING).stream().map(c->new ClaimView(c.getId(),c.getFoundItem().getId(),c.getClaimant().getId(),c.getClaimant().getFullName(),c.getVerificationDescription(),c.getStatus().name(),c.getCreatedAt(),c.getReviewedAt(),null,c.getAdminRemarks(),c.getProofPath()==null?null:"/api/claims/"+c.getId()+"/proof")).toList();
        List<ItemView> recentLost=lost.findTop8ByOrderByCreatedAtDesc().stream().map(i->ItemView.publicView(i,"lost-items")).toList();
        List<ItemView> recentFound=found.findTop8ByOrderByCreatedAtDesc().stream().map(i->ItemView.publicView(i,"found-items")).toList();
        return new AdminDashboardView(stats,categories,claimStatuses,months,audit.logs().stream().limit(10).toList(),pending,recentLost,recentFound);
    }
    @Transactional(readOnly=true)
    public StudentDashboardView student(String email){
        List<NotificationView> recent=notifications.findTop8ByRecipient_EmailOrderByCreatedAtDesc(email).stream().map(n->new NotificationView(n.getId(),n.getType(),n.getTitle(),n.getMessage(),n.getCreatedAt(),n.getReadAt(),n.getDeliveryStatus())).toList();
        return new StudentDashboardView(lost.countByOwner_Email(email),found.countByOwner_Email(email),matches.findMine(email).size(),
                claims.countByClaimant_EmailAndStatus(email,ClaimStatus.PENDING)+claims.countByClaimant_EmailAndStatus(email,ClaimStatus.UNDER_REVIEW),
                claims.countByClaimant_EmailAndStatus(email,ClaimStatus.APPROVED),recoveries.countByClaim_Claimant_EmailAndStatus(email,RecoveryStatus.RECOVERED),recent);
    }
    private Map<String,Long> monthMap(List<Object[]> rows){Map<String,Long> result=new TreeMap<>();for(Object[] row:rows)result.put(String.valueOf(row[0]),((Number)row[1]).longValue());return result;}
}
