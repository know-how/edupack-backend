package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumRubic;
import com.edupack.curriculummanagement.Repositories.CurriculumGradingCriteriaRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumRubicRepository;
import com.edupack.curriculummanagement.services.CurriculumRubicService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumRubic;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.serviceImpl
 * @DATE : 01/19/2025
 */
@Service
public class CurriculumRubicServiceImpl extends DomainServiceImpl<CurriculumRubic, CreateCurriculumRubic, CreateCurriculumRubic> implements
        CurriculumRubicService {
    private final CurriculumRubicRepository curriculumRubicRepository;
    private final CurriculumGradingCriteriaRepository curriculumGradingCriteriaRepository;

    public CurriculumRubicServiceImpl(CurriculumRubicRepository curriculumRubicRepository, CurriculumGradingCriteriaRepository curriculumGradingCriteriaRepository) {
        super(curriculumRubicRepository);
        this.curriculumRubicRepository = curriculumRubicRepository;
        this.curriculumGradingCriteriaRepository = curriculumGradingCriteriaRepository;
    }

    @Override
    protected Class<CurriculumRubic> getEntityClass() {
        return null;
    }

    @Override
    public CurriculumRubic create(CreateCurriculumRubic createCurriculumRubic) {
        try{
            if (curriculumRubicRepository.existsByTitle(createCurriculumRubic.getTitle())) {
                throw new InvalidRequestException("Curriculum already exists with this title : " + createCurriculumRubic.getTitle());
            }
            val rubic = CurriculumRubic.fromCommand(createCurriculumRubic);
            val gradingCriteria = curriculumGradingCriteriaRepository.findById(createCurriculumRubic.getGradingCriteria())
                    .orElseThrow(() -> new InvalidRequestException("Curriculum grading criteria does not exist"));

            rubic.setGradingCriteria(gradingCriteria);
            return curriculumRubicRepository.saveAndFlush(rubic);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CurriculumRubic update(CreateCurriculumRubic createCurriculumRubic) {
        try{
            if (curriculumRubicRepository.existsByTitleAndIdIsNot(createCurriculumRubic.getTitle(), createCurriculumRubic.getId())) {
                throw new InvalidRequestException("Curriculum already exists with this title : " + createCurriculumRubic.getTitle());
            }
            val rubic = findById(createCurriculumRubic.getId());
            val gradingCriteria = curriculumGradingCriteriaRepository.findById(createCurriculumRubic.getGradingCriteria())
                    .orElseThrow(() -> new InvalidRequestException("Curriculum grading criteria does not exist"));

            rubic.update(createCurriculumRubic);
            rubic.setGradingCriteria(gradingCriteria);
            return curriculumRubicRepository.saveAndFlush(rubic);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
