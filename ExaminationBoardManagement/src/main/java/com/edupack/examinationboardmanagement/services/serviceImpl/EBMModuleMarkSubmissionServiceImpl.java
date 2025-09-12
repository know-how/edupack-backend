package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.examinationboardmanagement.Models.EBMModuleMarkSubmission;
import com.edupack.examinationboardmanagement.Repositories.EBMModuleMarkSubmissionRepository;
import com.edupack.examinationboardmanagement.services.EBMModuleMarkSubmissionService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMModuleMarkSubmission;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.serviceImpl
 * @DATE : 06/24/2025
 */
@Service
public class EBMModuleMarkSubmissionServiceImpl extends DomainServiceImpl<EBMModuleMarkSubmission, CreateEBMModuleMarkSubmission,CreateEBMModuleMarkSubmission> implements
        EBMModuleMarkSubmissionService {
    private final EBMModuleMarkSubmissionRepository ebmModuleMarkSubmissionRepository;
    private final CurriculumCourseRepository curriculumCourseRepository;
    private final UserRepository userRepository;
    private final AdmissionStudentRepository admissionStudentRepository;


    public EBMModuleMarkSubmissionServiceImpl(EBMModuleMarkSubmissionRepository ebmModuleMarkSubmissionRepository, CurriculumCourseRepository curriculumCourseRepository, UserRepository userRepository, AdmissionStudentRepository admissionStudentRepository) {
        super(ebmModuleMarkSubmissionRepository);
        this.ebmModuleMarkSubmissionRepository = ebmModuleMarkSubmissionRepository;
        this.curriculumCourseRepository = curriculumCourseRepository;
        this.userRepository = userRepository;
        this.admissionStudentRepository = admissionStudentRepository;
    }

    @Override
    protected Class<EBMModuleMarkSubmission> getEntityClass() {
        return null;
    }

    @Override
    public EBMModuleMarkSubmission create(CreateEBMModuleMarkSubmission createEBMModuleMarkSubmission) {
        try{
            val course =curriculumCourseRepository.findById(createEBMModuleMarkSubmission.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val student = admissionStudentRepository.findById(createEBMModuleMarkSubmission.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val examiner = userRepository.findById(createEBMModuleMarkSubmission.getExaminer())
                    .orElseThrow(()->new RecordNotFoundException("Examiner not found"));
            val ebmModuleMarkSubmission = EBMModuleMarkSubmission.fromCommand(createEBMModuleMarkSubmission);
            ebmModuleMarkSubmission.setCurriculumCourse(course);
            ebmModuleMarkSubmission.setStudent(student);
            ebmModuleMarkSubmission.setExaminer(examiner);
            return ebmModuleMarkSubmissionRepository.save(ebmModuleMarkSubmission);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMModuleMarkSubmission update(CreateEBMModuleMarkSubmission createEBMModuleMarkSubmission) {
        try{
            val course =curriculumCourseRepository.findById(createEBMModuleMarkSubmission.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val student = admissionStudentRepository.findById(createEBMModuleMarkSubmission.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val examiner = userRepository.findById(createEBMModuleMarkSubmission.getExaminer())
                    .orElseThrow(()->new RecordNotFoundException("Examiner not found"));
            val ebmModuleMarkSubmission = findById(createEBMModuleMarkSubmission.getId());
            ebmModuleMarkSubmission.setCurriculumCourse(course);
            ebmModuleMarkSubmission.setStudent(student);
            ebmModuleMarkSubmission.setExaminer(examiner);
            return ebmModuleMarkSubmissionRepository.save(ebmModuleMarkSubmission);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
