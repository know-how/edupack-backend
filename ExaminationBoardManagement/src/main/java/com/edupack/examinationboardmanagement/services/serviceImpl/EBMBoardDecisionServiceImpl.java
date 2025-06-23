package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Models.CurriculumCourseResource;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.examinationboardmanagement.Models.EBMBoardDecision;
import com.edupack.examinationboardmanagement.Models.EBMExaminationBoardMeeting;
import com.edupack.examinationboardmanagement.Repositories.EBMBoardDecisionRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMExaminationBoardMeetingRepository;
import com.edupack.examinationboardmanagement.services.EBMBoardDecisionService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMBoardDecision;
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
public class EBMBoardDecisionServiceImpl extends DomainServiceImpl<EBMBoardDecision,CreateEBMBoardDecision, CreateEBMBoardDecision> implements
        EBMBoardDecisionService {
    private final EBMBoardDecisionRepository ebmBoardDecisionRepository;
    private final CurriculumCourseRepository curriculumCourseRepository;
    private final AdmissionStudentRepository  admissionStudentRepository;
    private final UserRepository userRepository;
    private final EBMExaminationBoardMeetingRepository ebmExaminationBoardMeetingRepository;

    public EBMBoardDecisionServiceImpl(EBMBoardDecisionRepository ebmBoardDecisionRepository, CurriculumCourseRepository curriculumCourseRepository, AdmissionStudentRepository admissionStudentRepository, UserRepository userRepository, EBMExaminationBoardMeetingRepository ebmExaminationBoardMeetingRepository) {
        super(ebmBoardDecisionRepository);
        this.ebmBoardDecisionRepository = ebmBoardDecisionRepository;
        this.curriculumCourseRepository = curriculumCourseRepository;
        this.admissionStudentRepository = admissionStudentRepository;
        this.userRepository = userRepository;
        this.ebmExaminationBoardMeetingRepository = ebmExaminationBoardMeetingRepository;
    }

    @Override
    protected Class<EBMBoardDecision> getEntityClass() {
        return null;
    }

    @Override
    public EBMBoardDecision create(CreateEBMBoardDecision createEBMBoardDecision) {
        try{
            val student = admissionStudentRepository.findById(createEBMBoardDecision.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val meeting = ebmExaminationBoardMeetingRepository.findById(createEBMBoardDecision.getMeeting())
                    .orElseThrow(()->new RecordNotFoundException("Meeting record not found"));
            val  createdBy = userRepository.findById(createEBMBoardDecision.getRecordedBy())
                    .orElseThrow(()->new RecordNotFoundException("User not found"));
            val course = curriculumCourseRepository.findById(createEBMBoardDecision.getCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course not found"));
            val boardDecision = EBMBoardDecision.fromCommand(createEBMBoardDecision);
            boardDecision.setStudent(student);
            boardDecision.setCourse(course);
            boardDecision.setRecordedBy(createdBy);
            boardDecision.setMeeting(meeting);
            return ebmBoardDecisionRepository.save(boardDecision);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMBoardDecision update(CreateEBMBoardDecision createEBMBoardDecision) {
        try{
            val student = admissionStudentRepository.findById(createEBMBoardDecision.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val meeting = ebmExaminationBoardMeetingRepository.findById(createEBMBoardDecision.getMeeting())
                    .orElseThrow(()->new RecordNotFoundException("Meeting record not found"));
            val  createdBy = userRepository.findById(createEBMBoardDecision.getRecordedBy())
                    .orElseThrow(()->new RecordNotFoundException("User not found"));
            val course = curriculumCourseRepository.findById(createEBMBoardDecision.getCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course not found"));
            val boardDecision = findById(createEBMBoardDecision.getId());
            boardDecision.setStudent(student);
            boardDecision.setCourse(course);
            boardDecision.setRecordedBy(createdBy);
            boardDecision.setMeeting(meeting);
            return ebmBoardDecisionRepository.save(boardDecision);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
