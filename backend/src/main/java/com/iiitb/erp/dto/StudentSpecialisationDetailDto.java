package com.iiitb.erp.dto;

import java.util.List;

public record StudentSpecialisationDetailDto(StudentSpecialisationDto summary, List<CourseCreditDto> courses) {
}
