package com.iiitb.erp.service;

import com.iiitb.erp.dto.ComputeResultDto;
import com.iiitb.erp.dto.CourseCreditDto;
import com.iiitb.erp.dto.SpecialisationCreditDto;
import com.iiitb.erp.dto.SpecialisationReportDto;
import com.iiitb.erp.dto.SpecialisationStatus;
import com.iiitb.erp.dto.StudentSpecialisationDetailDto;
import com.iiitb.erp.dto.StudentSpecialisationDto;
import com.iiitb.erp.entity.Course;
import com.iiitb.erp.entity.Specialisation;
import com.iiitb.erp.entity.SpecialisationCourse;
import com.iiitb.erp.entity.Student;
import com.iiitb.erp.entity.StudentCourse;
import com.iiitb.erp.exception.BadRequestException;
import com.iiitb.erp.exception.ResourceNotFoundException;
import com.iiitb.erp.mapper.StudentSpecialisationMapper;
import com.iiitb.erp.repository.DomainRepository;
import com.iiitb.erp.repository.SpecialisationCourseRepository;
import com.iiitb.erp.repository.SpecialisationRepository;
import com.iiitb.erp.repository.StudentCourseRepository;
import com.iiitb.erp.repository.StudentRepository;
import com.iiitb.erp.repository.projection.SpecialisationCreditRow;
import com.iiitb.erp.repository.projection.StudentCreditTotalRow;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Use case 5.2 - Compute Student Specialisation.
 *
 * Rule: a student has a specialisation if the sum of credits of the courses they
 * selected that belong to that specialisation is GREATER THAN
 * {@code specialisation.credits_required} (20). A student can earn several
 * specialisations; the "primary" one is the one with the most credits.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SpecialisationService {

    private final StudentRepository studentRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final SpecialisationRepository specialisationRepository;
    private final SpecialisationCourseRepository specialisationCourseRepository;
    private final DomainRepository domainRepository;

    // ------------------------------------------------------------------
    // The business rule - change it here if the definition ever changes
    // ------------------------------------------------------------------
    static boolean isEarned(int credits, int creditsRequired) {
        return credits > creditsRequired;
    }

    // ------------------------------------------------------------------
    // Admin: report of all students with filters
    // ------------------------------------------------------------------
    public SpecialisationReportDto getReport(Long domainId,
                                             Long specialisationId,
                                             SpecialisationStatus status,
                                             String search) {
        if (domainId != null && !domainRepository.existsById(domainId)) {
            throw new ResourceNotFoundException("Domain", domainId);
        }
        Specialisation filterSpec = null;
        if (specialisationId != null) {
            filterSpec = specialisationRepository.findById(specialisationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Specialisation", specialisationId));
        }
        SpecialisationStatus effectiveStatus = status == null ? SpecialisationStatus.ALL : status;
        if (filterSpec != null && effectiveStatus == SpecialisationStatus.NOT_SPECIALISED) {
            throw new BadRequestException(
                    "Conflicting filters: cannot filter by specialisation '" + filterSpec.getName()
                            + "' and status NOT_SPECIALISED at the same time");
        }

        List<Specialisation> allSpecs = specialisationRepository.findAll(Sort.by("specialisationId"));
        List<Student> students = studentRepository.findForReport(domainId, toSearchPattern(search));
        List<StudentSpecialisationDto> computed = compute(students, allSpecs);

        // summary over everything matching domain + search
        Map<String, Long> countBySpecialisation = new LinkedHashMap<>();
        for (Specialisation sp : allSpecs) {
            long count = computed.stream().filter(s -> s.earnedSpecialisations().contains(sp.getName())).count();
            countBySpecialisation.put(sp.getName(), count);
        }
        int specialisedCount = (int) computed.stream().filter(s -> !s.earnedSpecialisations().isEmpty()).count();

        // list filtered further by specialisation / status
        final String filterSpecName = filterSpec == null ? null : filterSpec.getName();
        List<StudentSpecialisationDto> filtered = computed.stream()
                .filter(s -> filterSpecName == null || s.earnedSpecialisations().contains(filterSpecName))
                .filter(s -> switch (effectiveStatus) {
                    case ALL -> true;
                    case SPECIALISED -> !s.earnedSpecialisations().isEmpty();
                    case NOT_SPECIALISED -> s.earnedSpecialisations().isEmpty();
                })
                .toList();

        return new SpecialisationReportDto(computed.size(), specialisedCount, countBySpecialisation, filtered);
    }

    // ------------------------------------------------------------------
    // Detail of one student (admin) / own detail (student)
    // ------------------------------------------------------------------
    public StudentSpecialisationDetailDto getStudentDetail(Long studentId) {
        Student student = studentRepository.findWithDetailsById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        return buildDetail(student);
    }

    public StudentSpecialisationDetailDto getStudentDetailByEmail(String email) {
        Student student = studentRepository.findWithDetailsByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No student record found for " + email));
        return buildDetail(student);
    }

    // ------------------------------------------------------------------
    // Admin: compute for everyone and store primary specialisation + total credits
    // ------------------------------------------------------------------
    @Transactional
    public ComputeResultDto computeAndSave() {
        List<Specialisation> allSpecs = specialisationRepository.findAll(Sort.by("specialisationId"));
        Map<String, Specialisation> specByName = allSpecs.stream()
                .collect(Collectors.toMap(Specialisation::getName, sp -> sp));

        List<Student> students = studentRepository.findForReport(null, null);
        List<StudentSpecialisationDto> computed = compute(students, allSpecs);

        int assigned = 0;
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            StudentSpecialisationDto result = computed.get(i);
            Specialisation primary = result.primarySpecialisation() == null
                    ? null
                    : specByName.get(result.primarySpecialisation());
            student.setSpecialisation(primary);
            student.setTotalCredits(result.totalCredits());
            if (primary != null) {
                assigned++;
            }
        }
        studentRepository.saveAll(students);
        return new ComputeResultDto(students.size(), assigned, students.size() - assigned, LocalDateTime.now());
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    /** Computes the specialisation summary for each student (same order as input). */
    private List<StudentSpecialisationDto> compute(List<Student> students, List<Specialisation> allSpecs) {
        if (students.isEmpty()) {
            return List.of();
        }
        List<Long> ids = students.stream().map(Student::getStudentId).toList();

        // studentId -> (specialisationId -> credits)
        Map<Long, Map<Long, Integer>> creditsByStudent = new HashMap<>();
        for (SpecialisationCreditRow row : studentCourseRepository.sumCreditsBySpecialisation(ids)) {
            creditsByStudent.computeIfAbsent(row.studentId(), k -> new HashMap<>())
                    .put(row.specialisationId(), row.credits().intValue());
        }
        Map<Long, Integer> totalByStudent = new HashMap<>();
        for (StudentCreditTotalRow row : studentCourseRepository.sumTotalCredits(ids)) {
            totalByStudent.put(row.studentId(), row.totalCredits().intValue());
        }

        List<StudentSpecialisationDto> result = new ArrayList<>(students.size());
        for (Student student : students) {
            Map<Long, Integer> credits = creditsByStudent.getOrDefault(student.getStudentId(), Map.of());
            result.add(summarise(student, totalByStudent.getOrDefault(student.getStudentId(), 0), credits, allSpecs));
        }
        return result;
    }

    private StudentSpecialisationDto summarise(Student student,
                                               int totalCredits,
                                               Map<Long, Integer> creditsBySpecId,
                                               List<Specialisation> allSpecs) {
        List<SpecialisationCreditDto> creditDtos = new ArrayList<>();
        List<String> earned = new ArrayList<>();
        String primary = null;
        int primaryCredits = -1;

        for (Specialisation sp : allSpecs) {
            int credits = creditsBySpecId.getOrDefault(sp.getSpecialisationId(), 0);
            boolean isEarned = isEarned(credits, sp.getCreditsRequired());
            creditDtos.add(new SpecialisationCreditDto(sp.getSpecialisationId(), sp.getCode(), sp.getName(),
                    credits, sp.getCreditsRequired(), isEarned));
            if (isEarned) {
                earned.add(sp.getName());
                // strictly greater -> on a tie the specialisation with the lower id wins
                if (credits > primaryCredits) {
                    primary = sp.getName();
                    primaryCredits = credits;
                }
            }
        }
        return StudentSpecialisationMapper.toDto(student, totalCredits, creditDtos, earned, primary);
    }

    private StudentSpecialisationDetailDto buildDetail(Student student) {
        List<Specialisation> allSpecs = specialisationRepository.findAll(Sort.by("specialisationId"));
        StudentSpecialisationDto summary = compute(List.of(student), allSpecs).get(0);

        List<Course> courses = studentCourseRepository.findWithCourseByStudentId(student.getStudentId()).stream()
                .map(StudentCourse::getCourse)
                .toList();
        Map<Long, List<String>> specCodesByCourse = new HashMap<>();
        if (!courses.isEmpty()) {
            List<Long> courseIds = courses.stream().map(Course::getCourseId).toList();
            for (SpecialisationCourse spc : specialisationCourseRepository.findByCourseIds(courseIds)) {
                specCodesByCourse.computeIfAbsent(spc.getCourse().getCourseId(), k -> new ArrayList<>())
                        .add(spc.getSpecialisation().getCode());
            }
        }
        List<CourseCreditDto> courseDtos = courses.stream()
                .map(c -> new CourseCreditDto(c.getCourseCode(), c.getName(), c.getCredits(),
                        specCodesByCourse.getOrDefault(c.getCourseId(), List.of()).stream().sorted().toList()))
                .toList();
        return new StudentSpecialisationDetailDto(summary, courseDtos);
    }

    private static String toSearchPattern(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        return "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
