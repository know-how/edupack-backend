package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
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

import java.util.List;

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
    private final HumanResourceEmployeeRepository employeeRepository;

    public CurriculumCourseSectionServiceImpl(CurriculumCoursesSectionRepository curriculumCoursesSectionRepository,
                                              CurriculumProgramRepository curriculumProgramRepository,
                                              CurriculumOutcomeRepository curriculumOutcomeRepository,
                                              HumanResourceEmployeeRepository employeeRepository) {
        super(curriculumCoursesSectionRepository);
        this.curriculumCoursesSectionRepository = curriculumCoursesSectionRepository;
        this.curriculumProgramRepository = curriculumProgramRepository;
        this.curriculumOutcomeRepository = curriculumOutcomeRepository;
        this.employeeRepository = employeeRepository;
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

            val section = CurriculumCourseSection.fromCommand(createCurriculumCourseSection);

            section.setCurriculumProgram(program);
            if (createCurriculumCourseSection.getCurriculumOutcome() != null) {
                section.setCurriculumOutcome(curriculumOutcomeRepository.findById(createCurriculumCourseSection.getCurriculumOutcome())
                        .orElseThrow(()-> new InvalidRequestException("Curriculum outcome not found")));
            }
            section.setEmployee(resolveEmployees(createCurriculumCourseSection));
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

            val section = findById(createCurriculumCourseSection.getId());

            section.update(createCurriculumCourseSection);
            section.setCurriculumProgram(program);
            section.setCurriculumOutcome(createCurriculumCourseSection.getCurriculumOutcome() == null ? null
                    : curriculumOutcomeRepository.findById(createCurriculumCourseSection.getCurriculumOutcome())
                            .orElseThrow(()-> new InvalidRequestException("Curriculum outcome not found")));
            if (createCurriculumCourseSection.getEmployee() != null) {
                section.setEmployee(resolveEmployees(createCurriculumCourseSection));
            }
            return curriculumCoursesSectionRepository.save(section);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    private List<HumanResourceEmployee> resolveEmployees(CreateCurriculumCourseSection command) {
        if (command.getEmployee() == null || command.getEmployee().isEmpty()) {
            return List.of();
        }
        return employeeRepository.findAllByIdIn(command.getEmployee());
    }
}
