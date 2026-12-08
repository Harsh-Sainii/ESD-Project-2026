package com.iiitb.erp.repository.projection;

/** Result row: total credits of all courses selected by one student. */
public record StudentCreditTotalRow(Long studentId, Long totalCredits) {
}
