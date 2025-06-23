package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.examinationboardmanagement.Models.EBMInternalModerationReport;
import com.edupack.examinationboardmanagement.Repositories.EBMInternalModerationReportRepository;
import com.edupack.examinationboardmanagement.services.EBMInternalModerationReportService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMInternalModerationReport;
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
public class EBMInternalModerationReportServiceImpl extends DomainServiceImpl<EBMInternalModerationReport,CreateEBMInternalModerationReport, CreateEBMInternalModerationReport> implements
        EBMInternalModerationReportService {
    private final EBMInternalModerationReportRepository ebmInternalModerationReportRepository;
    private final UserRepository userRepository;
    private final CurriculumCourseRepository curriculumCourseRepository;

    public EBMInternalModerationReportServiceImpl(EBMInternalModerationReportRepository ebmInternalModerationReportRepository, UserRepository userRepository, CurriculumCourseRepository curriculumCourseRepository) {
        super(ebmInternalModerationReportRepository);
        this.ebmInternalModerationReportRepository = ebmInternalModerationReportRepository;
        this.userRepository = userRepository;
        this.curriculumCourseRepository = curriculumCourseRepository;
    }

    @Override
    protected Class<EBMInternalModerationReport> getEntityClass() {
        return null;
    }

    @Override
    public EBMInternalModerationReport create(CreateEBMInternalModerationReport createEBMInternalModerationReport) {
        try{
            val moderator = userRepository.findById(createEBMInternalModerationReport.getModerator())
                    .orElseThrow(()->new RecordNotFoundException("Moderator not found"));
            val course = curriculumCourseRepository.findById(createEBMInternalModerationReport.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val ebmInternalModeraterReport = EBMInternalModerationReport.fromCommand(createEBMInternalModerationReport);
            ebmInternalModeraterReport.setModerator(moderator);
            ebmInternalModeraterReport.setCurriculumCourse(course);
            return ebmInternalModerationReportRepository.save(ebmInternalModeraterReport);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMInternalModerationReport update(CreateEBMInternalModerationReport createEBMInternalModerationReport) {
        try{
            val moderator = userRepository.findById(createEBMInternalModerationReport.getModerator())
                    .orElseThrow(()->new RecordNotFoundException("Moderator not found"));
            val course = curriculumCourseRepository.findById(createEBMInternalModerationReport.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val ebmInternalModeraterReport = findById(createEBMInternalModerationReport.getId());
            ebmInternalModeraterReport.update(createEBMInternalModerationReport);
            ebmInternalModeraterReport.setModerator(moderator);
            ebmInternalModeraterReport.setCurriculumCourse(course);
            return ebmInternalModerationReportRepository.save(ebmInternalModeraterReport);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
