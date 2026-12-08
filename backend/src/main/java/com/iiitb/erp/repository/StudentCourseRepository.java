package com.iiitb.erp.repository;

import com.iiitb.erp.entity.StudentCourse;
import com.iiitb.erp.repository.projection.SpecialisationCreditRow;
import com.iiitb.erp.repository.projection.StudentCreditTotalRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface StudentCourseRepository extends JpaRepository<StudentCourse, Long> {

    /**
     * THE core query of use case 5.2.
     * For every (student, specialisation) pair: sum of credits of the courses the
     * student selected that belong to that specialisation.
     * SQL equivalent:
     *   SELECT sc.student_id, spc.specialisation_id, SUM(c.credits)
     *   FROM student_courses sc
     *   JOIN courses c                 ON c.course_id = sc.course_id
     *   JOIN specialisation_course spc ON spc.course_id = c.course_id
     *   WHERE sc.student_id IN (...)
     *   GROUP BY sc.student_id, spc.specialisation_id;
     */
    @Query("""
            SELECT new com.iiitb.erp.repository.projection.SpecialisationCreditRow(
                       sc.student.studentId, spc.specialisation.specialisationId, SUM(c.credits))
            FROM StudentCourse sc
            JOIN sc.course c
            JOIN SpecialisationCourse spc ON spc.course = c
            WHERE sc.student.studentId IN :studentIds
            GROUP BY sc.student.studentId, spc.specialisation.specialisationId
            """)
    List<SpecialisationCreditRow> sumCreditsBySpecialisation(@Param("studentIds") Collection<Long> studentIds);

    /** Total credits of all selected courses (including courses outside any specialisation). */
    @Query("""
            SELECT new com.iiitb.erp.repository.projection.StudentCreditTotalRow(
                       sc.student.studentId, SUM(c.credits))
            FROM StudentCourse sc
            JOIN sc.course c
            WHERE sc.student.studentId IN :studentIds
            GROUP BY sc.student.studentId
            """)
    List<StudentCreditTotalRow> sumTotalCredits(@Param("studentIds") Collection<Long> studentIds);

    @Query("""
            SELECT sc FROM StudentCourse sc
            JOIN FETCH sc.course c
            WHERE sc.student.studentId = :studentId
            ORDER BY c.courseCode
            """)
    List<StudentCourse> findWithCourseByStudentId(@Param("studentId") Long studentId);
}
