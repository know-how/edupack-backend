package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantCertificates;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantCertificatesRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantCertificatesService;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.commands.CreateApplicantCertificates;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.serviceImpl
 * @Date 3/3/2023
 */
@Slf4j
@Service
public class RecruitmentApplicantCertificatesServiceImpl extends DomainServiceImpl<RecruitmentApplicantCertificates, CreateApplicantCertificates, CreateApplicantCertificates> implements
        RecruitmentApplicantCertificatesService {
    /* Created by knowhow on 3/3/2023 */

    private final RecruitmentApplicantCertificatesRepository recruitmentApplicantCertificatesRepository;
    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;

    public RecruitmentApplicantCertificatesServiceImpl(RecruitmentApplicantCertificatesRepository recruitmentApplicantCertificatesRepository, RecruitmentApplicantDetailService recruitmentApplicantDetailService) {
        super(recruitmentApplicantCertificatesRepository);
        this.recruitmentApplicantCertificatesRepository = recruitmentApplicantCertificatesRepository;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
    }

    @Override
    public RecruitmentApplicantCertificates create(CreateApplicantCertificates createApplicantCertificates) {
        try {
            val application = recruitmentApplicantDetailService.findById(createApplicantCertificates.getId());
            if(recruitmentApplicantCertificatesRepository.existsByName(createApplicantCertificates.getName())){
                throw new InvalidRequestException("Application already exists");
            }
            val certificate = RecruitmentApplicantCertificates.fromCommand(createApplicantCertificates);
//            certificate.setVerified(false);
            certificate.setApplicant(application);
            return recruitmentApplicantCertificatesRepository.save(certificate);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentApplicantCertificates update(CreateApplicantCertificates updateApplicantCertificates) {
        try {
//            validate(updateApplicant);
            if(recruitmentApplicantCertificatesRepository.existsByCertificateAndIdIsNot(updateApplicantCertificates.getCertificate(), updateApplicantCertificates.getId())){
                throw new InvalidRequestException("Certificate already exists");
            }
            val certificate = findById(updateApplicantCertificates.getId());
            certificate.update(updateApplicantCertificates);
            return recruitmentApplicantCertificatesRepository.save(certificate);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<RecruitmentApplicantCertificates> getEntityClass() {
        return null;
    }
}
 