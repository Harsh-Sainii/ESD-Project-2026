package com.iiitb.erp.dto;

/** Credits a student has in ONE specialisation and whether that earns it. */
public record SpecialisationCreditDto(
        Long specialisationId,
        String code,
        String name,
        int credits,
        int creditsRequired,
        boolean earned) {
}
