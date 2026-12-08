package com.iiitb.erp.repository;

import com.iiitb.erp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Students for the admin report. Both filters are optional (null = no filter).
     * {@code searchPattern} must already be lower-case and wrapped in %...%.
     */
    @Query("""
            SELECT s FROM Student s
            JOIN FETCH s.domain d
            LEFT JOIN FETCH s.specialisation
            WHERE (:domainId IS NULL OR d.domainId = :domainId)
              AND (:searchPattern IS NULL
                   OR LOWER(s.rollNumber) LIKE :searchPattern
                   OR LOWER(s.email) LIKE :searchPattern
                   OR LOWER(CONCAT(s.firstName, ' ', COALESCE(s.lastName, ''))) LIKE :searchPattern)
            ORDER BY s.rollNumber
            """)
    List<Student> findForReport(@Param("domainId") Long domainId,
                                @Param("searchPattern") String searchPattern);

    @Query("""
            SELECT s FROM Student s
            JOIN FETCH s.domain
            LEFT JOIN FETCH s.specialisation
            WHERE s.studentId = :studentId
            """)
    Optional<Student> findWithDetailsById(@Param("studentId") Long studentId);

    @Query("""
            SELECT s FROM Student s
            JOIN FETCH s.domain
            LEFT JOIN FETCH s.specialisation
            WHERE LOWER(s.email) = LOWER(:email)
            """)
    Optional<Student> findWithDetailsByEmail(@Param("email") String email);

    boolean existsByEmailIgnoreCase(String email);
}
