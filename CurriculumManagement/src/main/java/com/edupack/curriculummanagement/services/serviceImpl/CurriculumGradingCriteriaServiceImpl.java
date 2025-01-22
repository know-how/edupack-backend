package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
import com.edupack.curriculummanagement.Repositories.CurriculumGradingCriteriaRepository;
import com.edupack.curriculummanagement.services.CurriculumGradingCriteriaService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumGradingCriteria;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.serviceImpl
 * @DATE : 01/19/2025
 */
@Service
public class CurriculumGradingCriteriaServiceImpl extends DomainServiceImpl<CurriculumGradingCriteria, CreateCurriculumGradingCriteria,CreateCurriculumGradingCriteria> implements
        CurriculumGradingCriteriaService {
    private final CurriculumGradingCriteriaRepository curriculumGradingCriteriaRepository;

    public CurriculumGradingCriteriaServiceImpl(CurriculumGradingCriteriaRepository curriculumGradingCriteriaRepository) {
        super(curriculumGradingCriteriaRepository);
        this.curriculumGradingCriteriaRepository = curriculumGradingCriteriaRepository;
    }


    @Override
    protected Class<CurriculumGradingCriteria> getEntityClass() {
        return null;
    }

    @Override
    public CurriculumGradingCriteria create(CreateCurriculumGradingCriteria createCurriculumGradingCriteria) {
        try{
            if (curriculumGradingCriteriaRepository.existsByTitle(createCurriculumGradingCriteria.getTitle())) {
                throw new InvalidRequestException("Curriculum Grading Criteria already exists with this title : " + createCurriculumGradingCriteria.getTitle());
            }
            val grading = CurriculumGradingCriteria.fromCommand(createCurriculumGradingCriteria);
            return curriculumGradingCriteriaRepository.save(grading);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CurriculumGradingCriteria update(CreateCurriculumGradingCriteria createCurriculumGradingCriteria) {
        try{
            if (curriculumGradingCriteriaRepository.existsByTitleAndIdIsNot(createCurriculumGradingCriteria.getTitle(), createCurriculumGradingCriteria.getId())) {
                throw new InvalidRequestException("Grading criteria already exists with this title : " + createCurriculumGradingCriteria.getTitle());
            }
            val grading = findById(createCurriculumGradingCriteria.getId());
            grading.update(createCurriculumGradingCriteria);
            return curriculumGradingCriteriaRepository.save(grading);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
