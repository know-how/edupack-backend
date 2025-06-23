package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.admission.Repositories.AdmissionSemesterRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.examinationboardmanagement.Models.EBMBoardDecision;
import com.edupack.examinationboardmanagement.Models.EBMStudentResult;
import com.edupack.examinationboardmanagement.Repositories.EBMBoardDecisionRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMStudentResultRepository;
import com.edupack.examinationboardmanagement.services.EBMStudentResultService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMStudentResult;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.serviceImpl
 * @DATE : 06/22/2025
 */
@Service
public class EBMStudentResultServiceImpl extends DomainServiceImpl<EBMStudentResult, CreateEBMStudentResult,CreateEBMStudentResult> implements
        EBMStudentResultService {
    private final EBMStudentResultRepository ebmStudentResultRepository;
    private final AdmissionStudentRepository admissionStudentRepository;
    private final AdmissionSemesterRepository admissionSemesterRepository;
    private final CurriculumCourseRepository curriculumCourseRepository;
    private final EBMBoardDecisionRepository ebmBoardDecisionRepository;

    public EBMStudentResultServiceImpl(EBMStudentResultRepository ebmStudentResultRepository, AdmissionStudentRepository admissionStudentRepository, AdmissionSemesterRepository admissionSemesterRepository, CurriculumCourseRepository curriculumCourseRepository, EBMBoardDecisionRepository ebmBoardDecisionRepository) {
        super(ebmStudentResultRepository);
        this.ebmStudentResultRepository = ebmStudentResultRepository;
        this.admissionStudentRepository = admissionStudentRepository;
        this.admissionSemesterRepository = admissionSemesterRepository;
        this.curriculumCourseRepository = curriculumCourseRepository;
        this.ebmBoardDecisionRepository = ebmBoardDecisionRepository;
    }

    @Override
    protected Class<EBMStudentResult> getEntityClass() {
        return null;
    }

    @Override
    public EBMStudentResult create(CreateEBMStudentResult createEBMStudentResult) {
        try{
            val student = admissionStudentRepository.findById(createEBMStudentResult.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val course = curriculumCourseRepository.findById(createEBMStudentResult.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val semester = admissionSemesterRepository.findById(createEBMStudentResult.getSemester())
                    .orElseThrow(()->new RecordNotFoundException("Semester not found"));
            val decision = ebmBoardDecisionRepository.findById(createEBMStudentResult.getBoardDecision())
                    .orElseThrow(()->new RecordNotFoundException("Decision not found"));

            val ebmStudentResult = EBMStudentResult.fromCommand(createEBMStudentResult);
            ebmStudentResult.setStudent(student);
            ebmStudentResult.setCurriculumCourse(course);
            ebmStudentResult.setSemester(semester);
            ebmStudentResult.setBoardDecision(decision);
            return ebmStudentResultRepository.save(ebmStudentResult);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMStudentResult update(CreateEBMStudentResult createEBMStudentResult) {
        try{
            val student = admissionStudentRepository.findById(createEBMStudentResult.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val course = curriculumCourseRepository.findById(createEBMStudentResult.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val semester = admissionSemesterRepository.findById(createEBMStudentResult.getSemester())
                    .orElseThrow(()->new RecordNotFoundException("Semester not found"));
            val decision = ebmBoardDecisionRepository.findById(createEBMStudentResult.getBoardDecision())
                    .orElseThrow(()->new RecordNotFoundException("Decision not found"));

            val ebmStudentResult = findById(createEBMStudentResult.getId());
            ebmStudentResult.setStudent(student);
            ebmStudentResult.setCurriculumCourse(course);
            ebmStudentResult.setSemester(semester);
            ebmStudentResult.setBoardDecision(decision);
            return ebmStudentResultRepository.save(ebmStudentResult);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
