package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumCategory;
import com.edupack.curriculummanagement.Repositories.CurriculumCategoryRepository;
import com.edupack.curriculummanagement.services.CurriculumCategoryService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCategory;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.serviceImpl
 * @DATE : 01/18/2025
 */
@Service
public class CurriculumCategoryServiceImpl extends DomainServiceImpl<CurriculumCategory, CreateCurriculumCategory,CreateCurriculumCategory> implements
        CurriculumCategoryService {
    private final CurriculumCategoryRepository curriculumCategoryRepository;

    public CurriculumCategoryServiceImpl(CurriculumCategoryRepository curriculumCategoryRepository) {
        super(curriculumCategoryRepository);
        this.curriculumCategoryRepository = curriculumCategoryRepository;
    }

    @Override
    protected Class<CurriculumCategory> getEntityClass() {
        return null;
    }

    @Override
    public CurriculumCategory create(CreateCurriculumCategory createCurriculumCategory) {
        try{
            if (curriculumCategoryRepository.existsByCategory(createCurriculumCategory.getCategory())) {
                throw new InvalidRequestException("Category already exists [" + createCurriculumCategory.getCategory() + "] already exists");
            }
            val category = CurriculumCategory.fromCommand(createCurriculumCategory);
            return curriculumCategoryRepository.save(category);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CurriculumCategory update(CreateCurriculumCategory createCurriculumCategory) {
        try{
            if(curriculumCategoryRepository.existsByCategoryAndIdIsNot(createCurriculumCategory.getCategory(), createCurriculumCategory.getId())) {
                throw new InvalidRequestException("Category already exists [" + createCurriculumCategory.getCategory() + "] already exists");
            }

            val category = findById(createCurriculumCategory.getId());
            category.update(createCurriculumCategory);
            return curriculumCategoryRepository.save(category);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
