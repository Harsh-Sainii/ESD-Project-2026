package com.iiitb.erp.mapper;

import com.iiitb.erp.dto.DomainDto;
import com.iiitb.erp.dto.SpecialisationDto;
import com.iiitb.erp.entity.Domain;
import com.iiitb.erp.entity.Specialisation;

/** Entity -> DTO conversion for dropdown data. Entities are never returned directly by the API. */
public final class LookupMapper {

    private LookupMapper() {
    }

    public static DomainDto toDto(Domain d) {
        return new DomainDto(d.getDomainId(), d.getProgram(), d.getBatch(), d.getDisplayName());
    }

    public static SpecialisationDto toDto(Specialisation s) {
        return new SpecialisationDto(s.getSpecialisationId(), s.getCode(), s.getName(), s.getCreditsRequired());
    }
}
