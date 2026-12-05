package com.campusconnect.CampusConnect.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.campusconnect.CampusConnect.dto.ProfileUpdateRequest;
import com.campusconnect.CampusConnect.dto.ProfileView;
import com.campusconnect.CampusConnect.entity.Student;
import com.campusconnect.CampusConnect.entity.User;
import com.campusconnect.CampusConnect.repository.StudentRepository;
import com.campusconnect.CampusConnect.repository.UserRepository;

@Service
public class ProfileService {
    private final UserRepository users;private final StudentRepository students;private final AuditService audit;
    public ProfileService(UserRepository users,StudentRepository students,AuditService audit){this.users=users;this.students=students;this.audit=audit;}
    @Transactional(readOnly=true) public ProfileView get(String email){User user=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found"));Student profile=students.findByUser_Email(email).orElse(null);return view(user,profile);}
    @Transactional public ProfileView update(String email,ProfileUpdateRequest request){
        User user=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found"));
        Student profile=students.findByUser_Email(email).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"This account does not have a student profile"));
        String register=request.registerNumber().trim();if(students.existsByRegisterNumberAndIdNot(register,profile.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Register number already exists");
        user.setFullName(request.fullName().trim());profile.setName(request.fullName().trim());profile.setDepartment(request.department().trim());profile.setRegisterNumber(register);
        audit.record(email,"PROFILE_UPDATED","StudentProfile",profile.getId(),"Student profile updated",null);
        return view(user,profile);
    }
    private ProfileView view(User u,Student s){return new ProfileView(u.getId(),u.getFullName(),u.getEmail(),s==null?null:s.getDepartment(),s==null?null:s.getRegisterNumber(),u.getRole().name());}
}
