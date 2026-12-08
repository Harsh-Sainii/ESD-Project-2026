package com.iiitb.erp.repository;

import com.iiitb.erp.entity.SpecialisationCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SpecialisationCourseRepository extends JpaRepository<SpecialisationCourse, Long> {

    @Query("""
            SELECT spc FROM SpecialisationCourse spc
            JOIN FETCH spc.specialisation
            WHERE spc.course.courseId IN :courseIds
            """)
    List<SpecialisationCourse> findByCourseIds(@Param("courseIds") Collection<Long> courseIds);
}
