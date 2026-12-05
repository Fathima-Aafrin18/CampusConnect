package com.campusconnect.CampusConnect.service;

import java.time.Instant;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.campusconnect.CampusConnect.dto.ClaimRequest;
import com.campusconnect.CampusConnect.dto.ClaimView;
import com.campusconnect.CampusConnect.dto.RecoveryView;
import com.campusconnect.CampusConnect.entity.Claim;
import com.campusconnect.CampusConnect.entity.ClaimStatus;
import com.campusconnect.CampusConnect.entity.FoundItem;
import com.campusconnect.CampusConnect.entity.Recovery;
import com.campusconnect.CampusConnect.entity.RecoveryStatus;
import com.campusconnect.CampusConnect.entity.ReportStatus;
import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.entity.UserRole;
import com.campusconnect.CampusConnect.entity.AccountStatus;
import com.campusconnect.CampusConnect.repository.ClaimRepository;
import com.campusconnect.CampusConnect.repository.FoundItemRepository;
import com.campusconnect.CampusConnect.repository.RecoveryRepository;
import com.campusconnect.CampusConnect.repository.UserRepository;

@Service
public class ClaimService {
    private final ClaimRepository claims;
    private final FoundItemRepository foundItems;
    private final UserRepository users;
    private final RecoveryRepository recoveries;
    private final ImageStorageService images;
    private final AuditService audit;
    private final NotificationService notifications;

    public ClaimService(ClaimRepository claims, FoundItemRepository foundItems, UserRepository users,
            RecoveryRepository recoveries, ImageStorageService images,AuditService audit,NotificationService notifications) {
        this.claims=claims; this.foundItems=foundItems; this.users=users; this.recoveries=recoveries; this.images=images;this.audit=audit;this.notifications=notifications;
    }

    @Transactional
    public ClaimView submit(long foundId, String email, ClaimRequest request, MultipartFile proof) {
        FoundItem found=foundItems.findByIdForUpdate(foundId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Found report not found"));
        User claimant=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (found.getOwner().getId().equals(claimant.getId())) throw new ResponseStatusException(HttpStatus.CONFLICT,"You cannot claim an item you reported finding");
        if (found.getReportStatus()==ReportStatus.CLOSED || found.getReportStatus()==ReportStatus.CANCELLED || recoveries.existsByFoundItem_Id(foundId))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"This found item is no longer available to claim");
        if (claims.existsByFoundItem_IdAndClaimant_EmailAndStatusIn(foundId,email,List.of(ClaimStatus.PENDING,ClaimStatus.UNDER_REVIEW,ClaimStatus.APPROVED)))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"You already have an active claim for this item");
        Claim claim=new Claim(); claim.setFoundItem(found); claim.setClaimant(claimant);
        claim.setVerificationDescription(request.verificationDescription().trim());
        if (proof!=null && !proof.isEmpty()) claim.setProofPath(images.store("claims",proof));
        Claim saved=claims.save(claim);
        audit.record(email,"CLAIM_SUBMITTED","Claim",saved.getId(),"Ownership claim submitted",null);
        audit.recordStatus(email,"Claim",saved.getId(),null,ClaimStatus.PENDING.name(),"Claim submitted");
        notifications.send(email,"CLAIM_SUBMITTED","Claim submitted","Your ownership claim was submitted for administrator review.");
        for(User admin:users.findByRoleAndStatus(UserRole.ADMIN,AccountStatus.ACTIVE)) notifications.send(admin.getEmail(),"CLAIM_SUBMITTED","Claim awaiting review","A new ownership claim is waiting for review.");
        return view(saved, true);
    }

    @Transactional(readOnly=true)
    public List<ClaimView> mine(String email){return claims.findByClaimant_EmailOrderByCreatedAtDesc(email).stream().map(c->view(c,true)).toList();}
    @Transactional(readOnly=true)
    public List<ClaimView> all(){return claims.findAllByOrderByCreatedAtDesc().stream().map(c->view(c,true)).toList();}

    @Transactional
    public ClaimView review(long id,String reviewerEmail,String status,String remarks){
        Claim claim=claims.findByIdForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Claim not found"));
        User reviewer=users.findByEmail(reviewerEmail).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if(claim.getClaimant().getId().equals(reviewer.getId())) throw new AccessDeniedException("A claimant cannot review their own claim");
        if(claim.getStatus()!=ClaimStatus.PENDING && claim.getStatus()!=ClaimStatus.UNDER_REVIEW) throw new ResponseStatusException(HttpStatus.CONFLICT,"This claim has already been reviewed");
        ClaimStatus previous=claim.getStatus();
        FoundItem found=foundItems.findByIdForUpdate(claim.getFoundItem().getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Found report not found"));
        ClaimStatus result=ClaimStatus.valueOf(status);
        if(result==ClaimStatus.APPROVED){
            if (found.getReportStatus() == ReportStatus.CLOSED || found.getReportStatus() == ReportStatus.CANCELLED) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,"A closed or cancelled found report cannot be approved");
            }
            if(claims.countByFoundItem_IdAndStatus(found.getId(),ClaimStatus.APPROVED)>0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Another claim has already been approved");
            if(recoveries.existsByFoundItem_Id(found.getId())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Recovery has already started for this item");
            Recovery recovery=new Recovery(); recovery.setClaim(claim); recovery.setFoundItem(found); recovery.setStatus(RecoveryStatus.RECOVERY_PENDING); Recovery created=recoveries.save(recovery);
            audit.recordStatus(reviewerEmail,"Recovery",created.getId(),null,RecoveryStatus.RECOVERY_PENDING.name(),"Approved claim; handover pending");
        } else if(result!=ClaimStatus.REJECTED && result!=ClaimStatus.UNDER_REVIEW) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported review action");
        }
        claim.setStatus(result); claim.setReviewedAt(Instant.now()); claim.setReviewer(reviewer); claim.setAdminRemarks(remarks==null?null:remarks.trim());
        Claim saved=claims.save(claim);
        audit.record(reviewerEmail,"CLAIM_"+result.name(),"Claim",saved.getId(),"Claim status changed by an administrator",null);
        audit.recordStatus(reviewerEmail,"Claim",saved.getId(),previous.name(),result.name(),"Administrator review");
        String notice=result==ClaimStatus.APPROVED?"Your claim was approved. Campus staff will coordinate the physical handover.":result==ClaimStatus.REJECTED?"Your claim was not approved. Sign in to view any administrator remarks.":"Your claim is now under administrator review.";
        notifications.send(claim.getClaimant().getEmail(),"CLAIM_"+result.name(),"Claim status updated",notice);
        return view(saved,true);
    }

    @Transactional(readOnly=true)
    public Resource proof(long claimId,String email,boolean admin){
        Claim claim=claims.findById(claimId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Claim not found"));
        if(!admin && !claim.getClaimant().getEmail().equals(email)) throw new AccessDeniedException("You cannot view this proof");
        if(claim.getProofPath()==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Proof not provided");
        Resource resource=new org.springframework.core.io.FileSystemResource(images.resolve(claim.getProofPath()));
        if(!resource.exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Proof file not found");
        return resource;
    }

    @Transactional(readOnly=true)
    public List<RecoveryView> recoveries(){return recoveries.findAllByOrderByIdDesc().stream().map(this::view).toList();}

    @Transactional
    public RecoveryView completeRecovery(long id,String adminEmail,String remarks){
        Recovery recovery=recoveries.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Recovery not found"));
        if(recovery.getStatus()==RecoveryStatus.RECOVERED) throw new ResponseStatusException(HttpStatus.CONFLICT,"Recovery is already complete");
        User admin=users.findByEmail(adminEmail).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        recovery.setStatus(RecoveryStatus.RECOVERED); recovery.setConfirmedBy(admin); recovery.setRecoveredAt(Instant.now()); recovery.setRemarks(remarks==null?null:remarks.trim());
        RecoveryStatus oldStatus=RecoveryStatus.RECOVERY_PENDING;
        ReportStatus previousReportStatus=recovery.getFoundItem().getReportStatus();
        recovery.getFoundItem().setReportStatus(ReportStatus.CLOSED);
        foundItems.save(recovery.getFoundItem());
        Recovery saved=recoveries.save(recovery);
        audit.record(adminEmail,"ITEM_RECOVERED","Recovery",saved.getId(),"Physical handover confirmed",null);
        audit.recordStatus(adminEmail,"Recovery",saved.getId(),oldStatus.name(),RecoveryStatus.RECOVERED.name(),"Administrator confirmed handover");
        audit.recordStatus(adminEmail,"found-items",recovery.getFoundItem().getId(),previousReportStatus.name(),ReportStatus.CLOSED.name(),"Item handover confirmed");
        notifications.send(recovery.getClaim().getClaimant().getEmail(),"ITEM_RECOVERED","Item recovery complete","The administrator confirmed that the item handover is complete.");
        return view(saved);
    }

    private ClaimView view(Claim claim,boolean permitted){return new ClaimView(claim.getId(),claim.getFoundItem().getId(),claim.getClaimant().getId(),
            claim.getClaimant().getFullName(),permitted?claim.getVerificationDescription():null,claim.getStatus().name(),claim.getCreatedAt(),
            claim.getReviewedAt(),claim.getReviewer()==null?null:claim.getReviewer().getFullName(),claim.getAdminRemarks(),
            claim.getProofPath()==null?null:"/api/claims/"+claim.getId()+"/proof");}
    private RecoveryView view(Recovery recovery){return new RecoveryView(recovery.getId(),recovery.getFoundItem().getId(),recovery.getClaim().getId(),recovery.getStatus().name(),
            recovery.getConfirmedBy()==null?null:recovery.getConfirmedBy().getFullName(),recovery.getRemarks(),recovery.getRecoveredAt());}
}
