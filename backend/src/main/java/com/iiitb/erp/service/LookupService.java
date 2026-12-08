package com.iiitb.erp.service;

import com.iiitb.erp.dto.DomainDto;
import com.iiitb.erp.dto.SpecialisationDto;
import com.iiitb.erp.mapper.LookupMapper;
import com.iiitb.erp.repository.DomainRepository;
import com.iiitb.erp.repository.SpecialisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Data for the filter dropdowns. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LookupService {

    private final DomainRepository domainRepository;
    private final SpecialisationRepository specialisationRepository;

    public List<DomainDto> getDomains() {
        return domainRepository.findAll(Sort.by("program", "batch")).stream()
                .map(LookupMapper::toDto)
                .toList();
    }

    public List<SpecialisationDto> getSpecialisations() {
        return specialisationRepository.findAll(Sort.by("specialisationId")).stream()
                .map(LookupMapper::toDto)
                .toList();
    }
}
