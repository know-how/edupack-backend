package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.repositories.RecruitmentApplicantDetailRepository;
import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.models.HumanResourceDepartment;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.services.serviceImpl
 * @Date 15/11/2022
 */
@Slf4j
public class RecruitementApplicantDetailServiceImpl extends DomainServiceImpl<RecruitmentApplicantDetail, CreateApplicant, CreateApplicant> {
    /* Created by knowhow on 15/11/2022 */

    private final RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository;

    public RecruitementApplicantDetailServiceImpl(RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository) {
        super(recruitmentApplicantDetailRepository);
        this.recruitmentApplicantDetailRepository = recruitmentApplicantDetailRepository;
    }

    @Override
    public RecruitmentApplicantDetail create(CreateApplicant createApplicant) {
        try {
            validate(createApplicant);
            if(recruitmentApplicantDetailRepository.existsByEmail(createApplicant.getEmail())){
                throw new InvalidRequestException("Application already exits");
            }
            val applicantDetail = RecruitmentApplicantDetail.fromCommand(createApplicant);
            return recruitmentApplicantDetailRepository.save(applicantDetail);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentApplicantDetail update(CreateApplicant updateApplicant) {
        try {
            validate(updateApplicant);
//            if(recruitmentApplicantDetailRepository.existsByEmailAndCode(updateApplicant.getName(), updateApplicant.getCode())){
//                throw new InvalidRequestException("Department already exits");
//            }
            val applicant = findById(updateApplicant.getId());
            applicant.update(updateApplicant);
            return recruitmentApplicantDetailRepository.save(applicant);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }


    @Override
    protected Class<RecruitmentApplicantDetail> getEntityClass() {
        return null;
    }
}
 