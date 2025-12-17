package com.edupack.EmployeeEngagement.context.services.serviceImpl;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSurvey;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementSurveyRepository;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementSurveyService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementSurvey;
import com.edupack.commons.service.DomainServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.serviceImpl
 * @DATE : 09/21/2025-00:50
 */
@Service
public class HumanResourceEngagementSurveyServiceImpl extends DomainServiceImpl<HumanResourceEngagementSurvey, CreateHumanResourceEngagementSurvey,CreateHumanResourceEngagementSurvey> implements
        HumanResourceEngagementSurveyService {

    private final HumanResourceEngagementSurveyRepository humanResourceEngagementSurveyRepository;

    public HumanResourceEngagementSurveyServiceImpl(HumanResourceEngagementSurveyRepository humanResourceEngagementSurveyRepository) {
        super(humanResourceEngagementSurveyRepository);
        this.humanResourceEngagementSurveyRepository = humanResourceEngagementSurveyRepository;
    }

    @Override
    protected Class<HumanResourceEngagementSurvey> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceEngagementSurvey create(CreateHumanResourceEngagementSurvey createHumanResourceEngagementSurvey) {
        try{
            if (humanResourceEngagementSurveyRepository.existsByTitle(createHumanResourceEngagementSurvey.getTitle())){
                throw new RuntimeException("Survey already exists");
            }
            HumanResourceEngagementSurvey survey = HumanResourceEngagementSurvey.fromCommand(createHumanResourceEngagementSurvey);
            return humanResourceEngagementSurveyRepository.save(survey);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceEngagementSurvey update(CreateHumanResourceEngagementSurvey createHumanResourceEngagementSurvey) {
        try{
            if (humanResourceEngagementSurveyRepository.existsByTitleAndIdIsNot(createHumanResourceEngagementSurvey.getTitle(), createHumanResourceEngagementSurvey.getId())){
                throw new RuntimeException("Survey already exists");
            }
            HumanResourceEngagementSurvey survey = findById(createHumanResourceEngagementSurvey.getId());
            survey.update(createHumanResourceEngagementSurvey);
            return humanResourceEngagementSurveyRepository.save(survey);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
