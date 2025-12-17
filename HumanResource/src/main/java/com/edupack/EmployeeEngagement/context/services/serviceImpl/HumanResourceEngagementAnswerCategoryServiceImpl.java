package com.edupack.EmployeeEngagement.context.services.serviceImpl;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementAnswerCategory;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementAnswerCategoryRepository;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementAnswerCategoryService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementAnswerCategory;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementAnswerCategoryOption;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.serviceImpl
 * @DATE : 09/20/2025-22:34
 */
@Service
public class HumanResourceEngagementAnswerCategoryServiceImpl extends DomainServiceImpl<HumanResourceEngagementAnswerCategory, CreateHumanResourceEngagementAnswerCategory, CreateHumanResourceEngagementAnswerCategory> implements
        HumanResourceEngagementAnswerCategoryService {

    private final HumanResourceEngagementAnswerCategoryRepository humanResourceEngagementAnswerCategoryRepository;

    public HumanResourceEngagementAnswerCategoryServiceImpl(HumanResourceEngagementAnswerCategoryRepository humanResourceEngagementAnswerCategoryRepository) {
        super(humanResourceEngagementAnswerCategoryRepository);
        this.humanResourceEngagementAnswerCategoryRepository = humanResourceEngagementAnswerCategoryRepository;
    }

    @Override
    protected Class<HumanResourceEngagementAnswerCategory> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceEngagementAnswerCategory create(CreateHumanResourceEngagementAnswerCategory createHumanResourceEngagementAnswerCategory) {
        try{
            if (humanResourceEngagementAnswerCategoryRepository.existsByCategory(createHumanResourceEngagementAnswerCategory.getCategory())){
                throw new InvalidRequestException("Category already exists");
            }
            HumanResourceEngagementAnswerCategory answerCategory = HumanResourceEngagementAnswerCategory.fromCommand(createHumanResourceEngagementAnswerCategory);
            return humanResourceEngagementAnswerCategoryRepository.save(answerCategory);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceEngagementAnswerCategory update(CreateHumanResourceEngagementAnswerCategory createHumanResourceEngagementAnswerCategory) {
        try{
            if (humanResourceEngagementAnswerCategoryRepository.existsByCategory(createHumanResourceEngagementAnswerCategory.getCategory())){
                throw new InvalidRequestException("Category already exists");
            }
            HumanResourceEngagementAnswerCategory answerCategory = findById(createHumanResourceEngagementAnswerCategory.getId());
            answerCategory.update(createHumanResourceEngagementAnswerCategory);
            return humanResourceEngagementAnswerCategoryRepository.save(answerCategory);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
