package com.edupack.curriculummanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourse;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services
 * @DATE : 01/19/2025
 */
public interface CurriculumCourseService extends DomainService<CurriculumCourse, CreateCurriculumCourse, CreateCurriculumCourse> {
}
