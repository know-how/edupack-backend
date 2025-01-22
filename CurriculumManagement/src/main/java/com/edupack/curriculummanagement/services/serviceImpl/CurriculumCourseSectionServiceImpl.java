package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumCourseSection;
import com.edupack.curriculummanagement.Repositories.CurriculumCoursesSectionRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.services.CurriculumCoursesSectionService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseSection;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.serviceImpl
 * @DATE : 01/19/2025
 */
@Service
public class CurriculumCourseSectionServiceImpl extends DomainServiceImpl<CurriculumCourseSection, CreateCurriculumCourseSection, CreateCurriculumCourseSection> implements
        CurriculumCoursesSectionService {
    private final CurriculumCoursesSectionRepository curriculumCoursesSectionRepository;
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final CurriculumOutcomeRepository curriculumOutcomeRepository;

    public CurriculumCourseSectionServiceImpl(CurriculumCoursesSectionRepository curriculumCoursesSectionRepository, CurriculumProgramRepository curriculumProgramRepository, CurriculumOutcomeRepository curriculumOutcomeRepository) {
        super(curriculumCoursesSectionRepository);
        this.curriculumCoursesSectionRepository = curriculumCoursesSectionRepository;
        this.curriculumProgramRepository = curriculumProgramRepository;
        this.curriculumOutcomeRepository = curriculumOutcomeRepository;
    }

    @Override
    protected Class<CurriculumCourseSection> getEntityClass() {
        return null;
    }

    @Override
    public CurriculumCourseSection create(CreateCurriculumCourseSection createCurriculumCourseSection) {
        try{
            if(curriculumCoursesSectionRepository.existsByTitle(createCurriculumCourseSection.getTitle())){
                throw new InvalidRequestException("Curriculum course section already exists with title: " + createCurriculumCourseSection.getTitle());
            }
            val program = curriculumProgramRepository.findById(createCurriculumCourseSection.getCurriculumProgram())
                    .orElseThrow(()-> new InvalidRequestException("Curriculum program not found"));

            val outcome = curriculumOutcomeRepository.findById(createCurriculumCourseSection.getCurriculumOutcome())
                    .orElseThrow(()-> new InvalidRequestException("Curriculum outcome not found"));

            val section = CurriculumCourseSection.fromCommand(createCurriculumCourseSection);

            section.setCurriculumProgram(program);
            section.setCurriculumOutcome(outcome);
            return curriculumCoursesSectionRepository.save(section);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CurriculumCourseSection update(CreateCurriculumCourseSection createCurriculumCourseSection) {
        try{
            if(curriculumCoursesSectionRepository.existsByTitleAndIdIsNot(createCurriculumCourseSection.getTitle(), createCurriculumCourseSection.getId())){
                throw new InvalidRequestException("Curriculum course section already exists with title: " + createCurriculumCourseSection.getTitle());
            }
            val program = curriculumProgramRepository.findById(createCurriculumCourseSection.getCurriculumProgram())
                    .orElseThrow(()-> new InvalidRequestException("Curriculum program not found"));

            val outcome = curriculumOutcomeRepository.findById(createCurriculumCourseSection.getCurriculumOutcome())
                    .orElseThrow(()-> new InvalidRequestException("Curriculum outcome not found"));

            val section = CurriculumCourseSection.fromCommand(createCurriculumCourseSection);

            section.setCurriculumProgram(program);
            section.setCurriculumOutcome(outcome);
            return curriculumCoursesSectionRepository.save(section);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
