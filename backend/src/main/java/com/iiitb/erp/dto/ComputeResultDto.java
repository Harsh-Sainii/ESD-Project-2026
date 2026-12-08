package com.iiitb.erp.dto;

import java.time.LocalDateTime;

public record ComputeResultDto(int studentsProcessed, int specialisationAssigned, int noSpecialisation,
                               LocalDateTime computedAt) {
}
