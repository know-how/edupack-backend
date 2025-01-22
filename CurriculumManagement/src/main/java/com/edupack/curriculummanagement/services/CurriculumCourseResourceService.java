package com.edupack.curriculummanagement.services;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.commons.service.DomainService;
import com.edupack.curriculummanagement.Models.CurriculumCourseResource;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseResource;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services
 * @DATE : 01/19/2025
 */
public interface CurriculumCourseResourceService extends DomainService<CurriculumCourseResource, CreateCurriculumCourseResource,CreateCurriculumCourseResource> {
}
