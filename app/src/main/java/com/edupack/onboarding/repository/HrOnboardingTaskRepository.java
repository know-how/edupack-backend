package com.edupack.onboarding.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.onboarding.model.HrOnboardingTask;

import java.util.List;

public interface HrOnboardingTaskRepository extends BaseDao<HrOnboardingTask> {
    List<HrOnboardingTask> findByCaseIdAndDeletedFalseOrderBySortOrderAscIdAsc(Long caseId);
    List<HrOnboardingTask> findByCaseId(Long caseId);
}
