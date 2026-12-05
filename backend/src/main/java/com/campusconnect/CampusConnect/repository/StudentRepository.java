
package com.campusconnect.CampusConnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.campusconnect.CampusConnect.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    boolean existsByRegisterNumber(String registerNumber);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByRegisterNumberAndIdNot(String registerNumber, Long id);
    java.util.Optional<Student> findByUser_Email(String email);

    @Query("select s from Student s where " +
            "lower(s.name) like lower(concat('%', :keyword, '%')) or " +
            "lower(s.department) like lower(concat('%', :keyword, '%')) or " +
            "lower(s.email) like lower(concat('%', :keyword, '%')) or " +
            "lower(s.registerNumber) like lower(concat('%', :keyword, '%'))")
    java.util.List<Student> search(@Param("keyword") String keyword);
}
