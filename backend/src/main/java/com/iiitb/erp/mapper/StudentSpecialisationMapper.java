package com.iiitb.erp.mapper;

import com.iiitb.erp.dto.SpecialisationCreditDto;
import com.iiitb.erp.dto.StudentSpecialisationDto;
import com.iiitb.erp.entity.Student;

import java.util.List;

public final class StudentSpecialisationMapper {

    private StudentSpecialisationMapper() {
    }

    public static StudentSpecialisationDto toDto(Student s,
                                                 int totalCredits,
                                                 List<SpecialisationCreditDto> credits,
                                                 List<String> earned,
                                                 String primary) {
        return new StudentSpecialisationDto(
                s.getStudentId(),
                s.getRollNumber(),
                s.getFullName(),
                s.getEmail(),
                s.getDomain().getDomainId(),
                s.getDomain().getDisplayName(),
                totalCredits,
                credits,
                earned,
                primary,
                s.getSpecialisation() == null ? null : s.getSpecialisation().getName());
    }
}
