package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.examinationboardmanagement.Models.EBMExternalExaminerReport;
import com.edupack.examinationboardmanagement.Repositories.EBMExaminationBoardMeetingRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMExternalExaminerReportRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMExternalExaminerRepository;
import com.edupack.examinationboardmanagement.services.EBMExternalExaminerReportService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMExternalExaminerReport;
import lombok.val;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.serviceImpl
 * @DATE : 06/22/2025
 */
public class EBMExternalExaminerReportServiceImpl extends DomainServiceImpl<EBMExternalExaminerReport,CreateEBMExternalExaminerReport, CreateEBMExternalExaminerReport> implements
        EBMExternalExaminerReportService {
    private final EBMExternalExaminerReportRepository ebmExternalExaminerReportRepository;
    private final CurriculumCourseRepository  curriculumCourseRepository;
    private final EBMExaminationBoardMeetingRepository  ebmExaminationBoardMeetingRepository;
    private final EBMExternalExaminerRepository ebmExternalExaminerRepository;

    public EBMExternalExaminerReportServiceImpl(EBMExternalExaminerReportRepository ebmExternalExaminerReportRepository, CurriculumCourseRepository curriculumCourseRepository, EBMExaminationBoardMeetingRepository ebmExaminationBoardMeetingRepository, EBMExternalExaminerRepository ebmExternalExaminerRepository) {
        super(ebmExternalExaminerReportRepository);
        this.ebmExternalExaminerReportRepository = ebmExternalExaminerReportRepository;
        this.curriculumCourseRepository = curriculumCourseRepository;
        this.ebmExaminationBoardMeetingRepository = ebmExaminationBoardMeetingRepository;
        this.ebmExternalExaminerRepository = ebmExternalExaminerRepository;
    }

    @Override
    protected Class<EBMExternalExaminerReport> getEntityClass() {
        return null;
    }

    @Override
    public EBMExternalExaminerReport create(CreateEBMExternalExaminerReport createEBMExternalExaminerReport) {
        try{
            val course = curriculumCourseRepository.findById(createEBMExternalExaminerReport.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val ebmExternalExaminer = ebmExternalExaminerRepository.findById(createEBMExternalExaminerReport.getEbmExternalExaminer())
                    .orElseThrow(()->new RecordNotFoundException("Examiner not found"));
            val ebmExternalExaminerReport = EBMExternalExaminerReport.fromCommand(createEBMExternalExaminerReport);
            ebmExternalExaminerReport.setCurriculumCourse(course);
            ebmExternalExaminerReport.setEbmExternalExaminer(ebmExternalExaminer);
            return ebmExternalExaminerReportRepository.save(ebmExternalExaminerReport);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMExternalExaminerReport update(CreateEBMExternalExaminerReport createEBMExternalExaminerReport) {
        try{
            val course = curriculumCourseRepository.findById(createEBMExternalExaminerReport.getCurriculumCourse())
                    .orElseThrow(()->new RecordNotFoundException("Course/Module not found"));
            val ebmExternalExaminer = ebmExternalExaminerRepository.findById(createEBMExternalExaminerReport.getEbmExternalExaminer())
                    .orElseThrow(()->new RecordNotFoundException("Examiner not found"));
            val ebmExternalExaminerReport = findById(createEBMExternalExaminerReport.getId());
            ebmExternalExaminerReport.setCurriculumCourse(course);
            ebmExternalExaminerReport.setEbmExternalExaminer(ebmExternalExaminer);
            return ebmExternalExaminerReportRepository.save(ebmExternalExaminerReport);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
