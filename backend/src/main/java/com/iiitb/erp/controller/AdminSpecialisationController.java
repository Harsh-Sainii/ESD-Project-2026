package com.iiitb.erp.controller;

import com.iiitb.erp.dto.ComputeResultDto;
import com.iiitb.erp.dto.DomainDto;
import com.iiitb.erp.dto.SpecialisationDto;
import com.iiitb.erp.dto.SpecialisationReportDto;
import com.iiitb.erp.dto.SpecialisationStatus;
import com.iiitb.erp.dto.StudentSpecialisationDetailDto;
import com.iiitb.erp.service.LookupService;
import com.iiitb.erp.service.SpecialisationService;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints for employees of the Admin department (ROLE_ADMIN, enforced in SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminSpecialisationController {

    private final SpecialisationService specialisationService;
    private final LookupService lookupService;

    @GetMapping("/domains")
    public List<DomainDto> domains() {
        return lookupService.getDomains();
    }

    @GetMapping("/specialisations")
    public List<SpecialisationDto> specialisations() {
        return lookupService.getSpecialisations();
    }

    /**
     * Specialisation of all students, optionally filtered.
     * Example: GET /api/admin/students/specialisations?domainId=1&specialisationId=2&status=SPECIALISED&search=mt2026
     */
    @GetMapping("/students/specialisations")
    public SpecialisationReportDto report(
            @RequestParam(required = false)
            @Positive(message = "domainId must be a positive number") Long domainId,
            @RequestParam(required = false)
            @Positive(message = "specialisationId must be a positive number") Long specialisationId,
            @RequestParam(required = false, defaultValue = "ALL") SpecialisationStatus status,
            @RequestParam(required = false)
            @Size(max = 50, message = "search can be at most 50 characters")
            @Pattern(regexp = "^[A-Za-z0-9@. _-]*$",
                    message = "search may only contain letters, digits, spaces and @ . _ -") String search) {
        return specialisationService.getReport(domainId, specialisationId, status, search);
    }

    /** Course-level breakdown for one student. */
    @GetMapping("/students/{studentId}/specialisation")
    public StudentSpecialisationDetailDto studentDetail(
            @PathVariable @Positive(message = "studentId must be a positive number") Long studentId) {
        return specialisationService.getStudentDetail(studentId);
    }

    /** Recompute for every student and store the primary specialisation in students.specialisation. */
    @PostMapping("/students/specialisations/compute")
    public ComputeResultDto computeAndSave() {
        return specialisationService.computeAndSave();
    }
}
