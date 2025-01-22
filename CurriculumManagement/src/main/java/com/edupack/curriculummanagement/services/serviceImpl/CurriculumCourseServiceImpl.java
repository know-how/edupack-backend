package com.edupack.curriculummanagement.services.serviceImpl;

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
public class CurriculumCourseServiceImpl extends DomainServiceImpl<CurriculumCourse, CreateCurriculumCourse,CreateCurriculumCourse> implements
        CurriculumCourseService {
    private final CurriculumCourseRepository curriculumCourseRepository;
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final CurriculumOutcomeRepository curriculumOutcomeRepository;

    public CurriculumCourseServiceImpl(CurriculumCourseRepository curriculumCourseRepository, CurriculumProgramRepository curriculumProgramRepository, CurriculumOutcomeRepository curriculumOutcomeRepository) {
        super(curriculumCourseRepository);
        this.curriculumCourseRepository = curriculumCourseRepository;
        this.curriculumProgramRepository = curriculumProgramRepository;
        this.curriculumOutcomeRepository = curriculumOutcomeRepository;
    }

    @Override
    protected Class<CurriculumCourse> getEntityClass() {
        return null;
    }

    @Override
    public CurriculumCourse create(CreateCurriculumCourse createCurriculumCourse) {
        try{
            if (curriculumCourseRepository.existsByTitle(createCurriculumCourse.getTitle())) {
                throw new InvalidRequestException("Curriculum course already exists with title: " + createCurriculumCourse.getTitle());
            }
            val curriculumProgram = curriculumProgramRepository.findById(createCurriculumCourse.getCurriculumProgram())
                    .orElseThrow(() -> new InvalidRequestException("Curriculum program not found"));
            val curriculumOutcome = curriculumOutcomeRepository.findById(createCurriculumCourse.getCurriculumOutcome())
                    .orElseThrow(() -> new InvalidRequestException("Curriculum outcome not found"));
            val course = CurriculumCourse.fromCommand(createCurriculumCourse);
            course.setCurriculumProgram(curriculumProgram);
            course.setCurriculumOutcome(curriculumOutcome);
            return curriculumCourseRepository.save(course);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CurriculumCourse update(CreateCurriculumCourse createCurriculumCourse) {
        try{
            if (curriculumCourseRepository.existsByTitleAndIdIsNot(createCurriculumCourse.getTitle(), createCurriculumCourse.getId())) {
                throw new InvalidRequestException("Curricum course already exists with title: " + createCurriculumCourse.getTitle());
            }
            val course = findById(createCurriculumCourse.getId());
            course.update(createCurriculumCourse);
            return curriculumCourseRepository.save(course);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
