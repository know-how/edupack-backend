package com.edupack.curriculummanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumOutcome;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services
 * @DATE : 01/19/2025
 */
public interface CurriculumOutcomeService extends DomainService<CurriculumOutcome, CreateCurriculumOutcome,CreateCurriculumOutcome> {
}
