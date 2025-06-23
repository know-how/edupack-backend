package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.examinationboardmanagement.Models.EBMAcademicMisconductCase;
import com.edupack.examinationboardmanagement.Repositories.EBMAcademicMisconductCaseRepository;
import com.edupack.examinationboardmanagement.services.EBMAcademicMisconductCaseService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMAcademicMisconductCase;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.serviceImpl
 * @DATE : 06/22/2025
 */
@Service
public class EBMAcademicMisconductCaseServiceImpl extends DomainServiceImpl<EBMAcademicMisconductCase, CreateEBMAcademicMisconductCase, CreateEBMAcademicMisconductCase> implements
        EBMAcademicMisconductCaseService{
    private final EBMAcademicMisconductCaseRepository ebmAcademicMisconductCaseRepository;
    private final CurriculumCourseRepository  curriculumCourseRepository;
    private final  UserRepository userRepository;
    private final AdmissionStudentRepository  admissionStudentRepository;

    public EBMAcademicMisconductCaseServiceImpl(EBMAcademicMisconductCaseRepository ebmAcademicMisconductCaseRepository, CurriculumCourseRepository curriculumCourseRepository, UserRepository userRepository, AdmissionStudentRepository admissionStudentRepository) {
        super(ebmAcademicMisconductCaseRepository);
        this.ebmAcademicMisconductCaseRepository = ebmAcademicMisconductCaseRepository;
        this.curriculumCourseRepository = curriculumCourseRepository;
        this.userRepository = userRepository;
        this.admissionStudentRepository = admissionStudentRepository;
    }

    @Override
    protected Class<EBMAcademicMisconductCase> getEntityClass() {
        return null;
    }

    @Override
    public EBMAcademicMisconductCase create(CreateEBMAcademicMisconductCase createEBMAcademicMisconductCase) {
        try{
            val reporter = userRepository.findById(createEBMAcademicMisconductCase.getReportedBy())
                    .orElseThrow(()->new RecordNotFoundException("Reporter user not found"));
            val student = admissionStudentRepository.findById(createEBMAcademicMisconductCase.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val course = curriculumCourseRepository.findById(createEBMAcademicMisconductCase.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val ebmAcademicMisconduct = EBMAcademicMisconductCase.fromCommand(createEBMAcademicMisconductCase);
            ebmAcademicMisconduct.setReportedBy(reporter);
            ebmAcademicMisconduct.setStudent(student);
            ebmAcademicMisconduct.setCurriculumCourse(course);
            return ebmAcademicMisconductCaseRepository.save(ebmAcademicMisconduct);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMAcademicMisconductCase update(CreateEBMAcademicMisconductCase createEBMAcademicMisconductCase) {
        try{
            val reporter = userRepository.findById(createEBMAcademicMisconductCase.getReportedBy())
                    .orElseThrow(()->new RecordNotFoundException("Reporter user not found"));
            val student = admissionStudentRepository.findById(createEBMAcademicMisconductCase.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val course = curriculumCourseRepository.findById(createEBMAcademicMisconductCase.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val ebmAcademicMisconduct = findById(createEBMAcademicMisconductCase.getId());
            ebmAcademicMisconduct.setReportedBy(reporter);
            ebmAcademicMisconduct.setStudent(student);
            ebmAcademicMisconduct.setCurriculumCourse(course);
            return ebmAcademicMisconductCaseRepository.save(ebmAcademicMisconduct);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
