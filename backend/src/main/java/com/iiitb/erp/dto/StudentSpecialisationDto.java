package com.iiitb.erp.dto;

import java.util.List;

/** One row of the admin report: a student and their computed specialisation(s). */
public record StudentSpecialisationDto(
        Long studentId,
        String rollNumber,
        String name,
        String email,
        Long domainId,
        String domainName,
        int totalCredits,
        List<SpecialisationCreditDto> credits,
        List<String> earnedSpecialisations,
        String primarySpecialisation,
        String savedSpecialisation) {
}
