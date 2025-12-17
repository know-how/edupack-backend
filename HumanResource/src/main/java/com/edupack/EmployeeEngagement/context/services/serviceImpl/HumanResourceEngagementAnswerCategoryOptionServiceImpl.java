package com.edupack.EmployeeEngagement.context.services.serviceImpl;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementAnswerCategoryOption;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementAnswerCategoryOptionRepository;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementAnswerCategoryOptionService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementAnswerCategoryOption;
import com.edupack.commons.service.DomainServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.serviceImpl
 * @DATE : 09/20/2025-23:08
 */
@Service
public class HumanResourceEngagementAnswerCategoryOptionServiceImpl extends DomainServiceImpl<HumanResourceEngagementAnswerCategoryOption, CreateHumanResourceEngagementAnswerCategoryOption,CreateHumanResourceEngagementAnswerCategoryOption> implements
        HumanResourceEngagementAnswerCategoryOptionService {
    private final HumanResourceEngagementAnswerCategoryOptionRepository humanResourceEngagementAnswerCategoryOptionRepository;

    public HumanResourceEngagementAnswerCategoryOptionServiceImpl(HumanResourceEngagementAnswerCategoryOptionRepository humanResourceEngagementAnswerCategoryOptionRepository) {
        super(humanResourceEngagementAnswerCategoryOptionRepository);
        this.humanResourceEngagementAnswerCategoryOptionRepository = humanResourceEngagementAnswerCategoryOptionRepository;
    }

    @Override
    protected Class<HumanResourceEngagementAnswerCategoryOption> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceEngagementAnswerCategoryOption create(CreateHumanResourceEngagementAnswerCategoryOption createHumanResourceEngagementAnswerCategoryOption) {
        return null;
    }

    @Override
    public HumanResourceEngagementAnswerCategoryOption update(CreateHumanResourceEngagementAnswerCategoryOption createHumanResourceEngagementAnswerCategoryOption) {
        return null;
    }
}
