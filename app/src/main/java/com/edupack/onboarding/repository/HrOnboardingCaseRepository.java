package com.edupack.onboarding.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.onboarding.model.HrOnboardingCase;

import java.util.List;

public interface HrOnboardingCaseRepository extends BaseDao<HrOnboardingCase> {
    List<HrOnboardingCase> findByDeletedFalseOrderByIdDesc();
    boolean existsByEmployeeId(Long employeeId);
}
