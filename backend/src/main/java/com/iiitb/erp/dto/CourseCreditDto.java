package com.iiitb.erp.dto;

import java.util.List;

public record CourseCreditDto(String courseCode, String name, int credits, List<String> specialisationCodes) {
}
