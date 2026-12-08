package com.iiitb.erp.repository.projection;

/** Result row of the aggregation query: total credits of one student in one specialisation. */
public record SpecialisationCreditRow(Long studentId, Long specialisationId, Long credits) {
}
