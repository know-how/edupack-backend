package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.models.RecruitmentApplicantStageApprover;
import com.edupack.Recruitment.context.repositories.RecruitmentApplicantStageApproverRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantApprovalStageService;
import com.edupack.Recruitment.context.services.RecruitmentApplicantStageApproverService;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentStageApprover;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.services.HumanResourceEmployeeService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.serviceImpl
 * @Date 5/3/2023
 */
@Slf4j
@Service
public class RecruitmentApplicantStageApproverServiceImpl<HumanResourceResourceService> extends DomainServiceImpl<RecruitmentApplicantStageApprover, CreateRecruitmentStageApprover, CreateRecruitmentStageApprover>
implements RecruitmentApplicantStageApproverService {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantStageApproverRepository recruitmentApplicantStageApproverRepository;
    private final RecruitmentApplicantApprovalStageService recruitmentApplicantApprovalStageService;
    private  final HumanResourceEmployeeService humanResourceEmployeeService;

    public RecruitmentApplicantStageApproverServiceImpl(
            RecruitmentApplicantStageApproverRepository recruitmentApplicantStageApproverRepository,
            RecruitmentApplicantApprovalStageService recruitmentApplicantApprovalStageService,
            HumanResourceEmployeeService humanResourceEmployeeService
    ) {
        super(recruitmentApplicantStageApproverRepository);
        this.recruitmentApplicantStageApproverRepository = recruitmentApplicantStageApproverRepository;
        this.recruitmentApplicantApprovalStageService = recruitmentApplicantApprovalStageService;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public RecruitmentApplicantStageApprover create(CreateRecruitmentStageApprover createRecruitmentStageApprover) {
        try{
            val approver = humanResourceEmployeeService.findById(createRecruitmentStageApprover.getApprover());
            val stage = recruitmentApplicantApprovalStageService.findById(createRecruitmentStageApprover.getStage());
//            if(recruitmentApplicantCertificatesRepository.exitsByName(createApplicantCertificates.getName())){
//                throw new InvalidRequestException("Application already exits");
//            }
            RecruitmentApplicantStageApprover recruitmentApplicantStageApprover =new RecruitmentApplicantStageApprover();
            recruitmentApplicantStageApprover.setApprover(approver);
            recruitmentApplicantStageApprover.setStage(stage);
            return recruitmentApplicantStageApproverRepository.save(recruitmentApplicantStageApprover);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    public RecruitmentApplicantStageApprover update(CreateRecruitmentStageApprover createRecruitmentStageApprover) {
//        try {
////            validate(updateApplicant);
//            if(recruitmentApplicantCertificatesRepository.existsByCertificateAndIdIsNot(updateApplicantCertificates.getCertificate(), updateApplicantCertificates.getId())){
//                throw new InvalidRequestException("Certificate already exits");
//            }
//            val certificate = findById(updateApplicantCertificates.getId());
//            certificate.update(updateApplicantCertificates);
//            return recruitmentApplicantCertificatesRepository.save(certificate);
//        }catch (Exception ex) {
//            log.error("### Error message : {}", ex.getMessage());
//            log.error("### Error : ", ex);
//            throw new InvalidRequestException("Error updating record");
//        }
        return null;
    }

    @Override
    protected Class<RecruitmentApplicantStageApprover> getEntityClass() {
        return null;
    }
}
 