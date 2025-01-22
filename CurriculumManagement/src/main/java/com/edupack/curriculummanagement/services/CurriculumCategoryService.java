package com.edupack.curriculummanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.curriculummanagement.Models.CurriculumCategory;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCategory;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services
 * @DATE : 01/18/2025
 */
public interface CurriculumCategoryService extends DomainService<CurriculumCategory, CreateCurriculumCategory, CreateCurriculumCategory> {
}
