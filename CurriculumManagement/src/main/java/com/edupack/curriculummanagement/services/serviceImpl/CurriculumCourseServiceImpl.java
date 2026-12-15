package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.services.CurriculumCourseService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourse;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.serviceImpl
 * @DATE : 01/19/2025
 */
@Service
public class CurriculumCourseServiceImpl
        extends DomainServiceImpl<CurriculumCourse, CreateCurriculumCourse, CreateCurriculumCourse> implements
        CurriculumCourseService {
    private final CurriculumCourseRepository curriculumCourseRepository;
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final CurriculumOutcomeRepository curriculumOutcomeRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final com.edupack.utilities.ai.AiSearchService aiSearchService;

    public CurriculumCourseServiceImpl(CurriculumCourseRepository curriculumCourseRepository,
            CurriculumProgramRepository curriculumProgramRepository,
            CurriculumOutcomeRepository curriculumOutcomeRepository,
            HumanResourceEmployeeRepository employeeRepository,
            com.edupack.utilities.ai.AiSearchService aiSearchService) {
        super(curriculumCourseRepository);
        this.curriculumCourseRepository = curriculumCourseRepository;
        this.curriculumProgramRepository = curriculumProgramRepository;
        this.curriculumOutcomeRepository = curriculumOutcomeRepository;
        this.employeeRepository = employeeRepository;
        this.aiSearchService = aiSearchService;
    }

    @Override
    protected Class<CurriculumCourse> getEntityClass() {
        return null;
    }

    @Override
    public CurriculumCourse create(CreateCurriculumCourse createCurriculumCourse) {
        try {
            if (curriculumCourseRepository.existsByTitle(createCurriculumCourse.getTitle())) {
                throw new InvalidRequestException(
                        "Curriculum course already exists with title: " + createCurriculumCourse.getTitle());
            }
            val curriculumProgram = curriculumProgramRepository.findById(createCurriculumCourse.getCurriculumProgram())
                    .orElseThrow(() -> new InvalidRequestException("Curriculum program not found"));
            val course = CurriculumCourse.fromCommand(createCurriculumCourse);
            course.setCurriculumProgram(curriculumProgram);
            if (createCurriculumCourse.getCurriculumOutcome() != null) {
                course.setCurriculumOutcome(curriculumOutcomeRepository.findById(createCurriculumCourse.getCurriculumOutcome())
                        .orElseThrow(() -> new InvalidRequestException("Curriculum outcome not found")));
            }
            if (createCurriculumCourse.getInstructor() != null) {
                course.setInstructor(employeeRepository.findById(createCurriculumCourse.getInstructor())
                        .orElseThrow(() -> new InvalidRequestException("Curriculum instructor not found")));
            }
            CurriculumCourse savedCourse = curriculumCourseRepository.save(course);

            // Index for AI Search
            try {
                String description = "Course: " + savedCourse.getTitle() +
                        ", Code: " + savedCourse.getCode() +
                        ", Description: " + savedCourse.getDescription();
                aiSearchService.indexEntity(savedCourse.getId().toString(), description);
            } catch (Exception e) {
                // log.error("Failed to index course for AI search", e); // Ensure SLF4J is
                // available or use System.err
            }

            return savedCourse;
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CurriculumCourse update(CreateCurriculumCourse createCurriculumCourse) {
        try {
            if (curriculumCourseRepository.existsByTitleAndIdIsNot(createCurriculumCourse.getTitle(),
                    createCurriculumCourse.getId())) {
                throw new InvalidRequestException(
                        "Curricum course already exists with title: " + createCurriculumCourse.getTitle());
            }
            val course = findById(createCurriculumCourse.getId());
            val curriculumProgram = curriculumProgramRepository.findById(createCurriculumCourse.getCurriculumProgram())
                    .orElseThrow(() -> new InvalidRequestException("Curriculum program not found"));
            course.update(createCurriculumCourse);
            course.setCurriculumProgram(curriculumProgram);
            course.setCurriculumOutcome(createCurriculumCourse.getCurriculumOutcome() == null ? null
                    : curriculumOutcomeRepository.findById(createCurriculumCourse.getCurriculumOutcome())
                            .orElseThrow(() -> new InvalidRequestException("Curriculum outcome not found")));
            course.setInstructor(createCurriculumCourse.getInstructor() == null ? null
                    : employeeRepository.findById(createCurriculumCourse.getInstructor())
                            .orElseThrow(() -> new InvalidRequestException("Curriculum instructor not found")));
            return curriculumCourseRepository.save(course);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
