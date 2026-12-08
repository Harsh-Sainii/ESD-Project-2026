package com.iiitb.erp.dto;

import java.util.List;
import java.util.Map;

/**
 * Admin report. The summary numbers cover all students matching the domain/search
 * filters; {@code students} is additionally filtered by specialisation/status.
 */
public record SpecialisationReportDto(
        int totalStudents,
        int specialisedStudents,
        Map<String, Long> countBySpecialisation,
        List<StudentSpecialisationDto> students) {
}
