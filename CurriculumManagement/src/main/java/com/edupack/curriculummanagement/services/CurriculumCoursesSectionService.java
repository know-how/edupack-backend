package com.edupack.curriculummanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.curriculummanagement.Models.CurriculumCourseSection;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseSection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services
 * @DATE : 01/19/2025
 */
public interface CurriculumCoursesSectionService extends DomainService<CurriculumCourseSection,CreateCurriculumCourseSection, CreateCurriculumCourseSection> {
}
