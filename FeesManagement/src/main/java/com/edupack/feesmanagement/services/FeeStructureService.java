package com.edupack.feesmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.services.commands.CreateFeeStructure;

import java.util.Map;

public interface FeeStructureService extends DomainService<FeeStructure, CreateFeeStructure, CreateFeeStructure> {
    FeeStructure publish(Long id);
    FeeStructure archive(Long id);
    FeeStructure createNewVersion(Long id);
    FeeStructure duplicateToAcademicYear(Long id, Long academicYearId, String name);
    Map<String, Object> detail(Long id);
}
