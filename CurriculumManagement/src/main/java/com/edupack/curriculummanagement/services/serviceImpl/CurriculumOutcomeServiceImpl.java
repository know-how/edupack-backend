package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.Repositories.CurriculumCategoryRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumGradingCriteriaRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.services.CurriculumOutcomeService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumOutcome;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.serviceImpl
 * @DATE : 01/19/2025
 */
@Service
public class CurriculumOutcomeServiceImpl extends DomainServiceImpl<CurriculumOutcome, CreateCurriculumOutcome,CreateCurriculumOutcome> implements
        CurriculumOutcomeService {
    private final CurriculumOutcomeRepository curriculumOutcomeRepository;
    private final CurriculumCategoryRepository curriculumCategoryRepository;
    private final CurriculumGradingCriteriaRepository curriculumGradingCriteriaRepository;

    public CurriculumOutcomeServiceImpl(CurriculumOutcomeRepository curriculumOutcomeRepository,
                                        CurriculumCategoryRepository curriculumCategoryRepository,
                                        CurriculumGradingCriteriaRepository curriculumGradingCriteriaRepository) {
        super(curriculumOutcomeRepository);
        this.curriculumOutcomeRepository = curriculumOutcomeRepository;
        this.curriculumCategoryRepository = curriculumCategoryRepository;
        this.curriculumGradingCriteriaRepository = curriculumGradingCriteriaRepository;
    }

    @Override
    protected Class<CurriculumOutcome> getEntityClass() {
        return null;
    }

    @Override
    public CurriculumOutcome create(CreateCurriculumOutcome createCurriculumOutcome) {
        try{
            if (curriculumOutcomeRepository.existsByTitle(createCurriculumOutcome.getTitle())) {
                throw new InvalidRequestException("Curriculum already exists with this title : " + createCurriculumOutcome.getTitle());
            }
            val outcome = CurriculumOutcome.fromCommand(createCurriculumOutcome);
            if (createCurriculumOutcome.getCategory() != null) {
                outcome.setCategory(curriculumCategoryRepository.findById(createCurriculumOutcome.getCategory())
                        .orElseThrow(() -> new InvalidRequestException("Curriculum category does not exist")));
            }
            if (createCurriculumOutcome.getGradingCriteria() != null) {
                outcome.setGrading(curriculumGradingCriteriaRepository.findById(createCurriculumOutcome.getGradingCriteria())
                        .orElseThrow(() -> new InvalidRequestException("Curriculum grading criteria does not exist")));
            }
            return curriculumOutcomeRepository.saveAndFlush(outcome);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CurriculumOutcome update(CreateCurriculumOutcome createCurriculumOutcome) {
        try{
            if (curriculumOutcomeRepository.existsByTitleAndIdIsNot(createCurriculumOutcome.getTitle(), createCurriculumOutcome.getId())) {
                throw new InvalidRequestException("Curriculum already exists with this title : " + createCurriculumOutcome.getTitle());
            }
            val outcome = findById(createCurriculumOutcome.getId());

            outcome.update(createCurriculumOutcome);
            outcome.setCategory(createCurriculumOutcome.getCategory() == null ? null
                    : curriculumCategoryRepository.findById(createCurriculumOutcome.getCategory())
                            .orElseThrow(() -> new InvalidRequestException("Curriculum category does not exist")));
            outcome.setGrading(createCurriculumOutcome.getGradingCriteria() == null ? null
                    : curriculumGradingCriteriaRepository.findById(createCurriculumOutcome.getGradingCriteria())
                            .orElseThrow(() -> new InvalidRequestException("Curriculum grading criteria does not exist")));
            return curriculumOutcomeRepository.saveAndFlush(outcome);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
