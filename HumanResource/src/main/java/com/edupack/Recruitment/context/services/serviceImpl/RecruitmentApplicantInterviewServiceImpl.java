package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.models.RecruitmentApplicantInterview;
import com.edupack.Recruitment.context.repositories.RecruitmentApplicantInterviewRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentApplicantInterviewService;
import com.edupack.Recruitment.context.services.commands.CreateInterview;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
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
public class RecruitmentApplicantInterviewServiceImpl extends DomainServiceImpl<RecruitmentApplicantInterview, CreateInterview, CreateInterview>
implements RecruitmentApplicantInterviewService {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantInterviewRepository recruitmentApplicantInterviewRepository;
    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;

    public RecruitmentApplicantInterviewServiceImpl(RecruitmentApplicantInterviewRepository recruitmentApplicantInterviewRepository, RecruitmentApplicantDetailService recruitmentApplicantDetailService) {
        super(recruitmentApplicantInterviewRepository);
        this.recruitmentApplicantInterviewRepository = recruitmentApplicantInterviewRepository;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
    }

    @Override
    public RecruitmentApplicantInterview create(CreateInterview createInterview) {
        try {
            val applicant = recruitmentApplicantDetailService.findById(createInterview.getApplicant());
            if(recruitmentApplicantInterviewRepository.existsByApplicantIdAndCreatedBy(createInterview.getApplicant(), createInterview.getCreatedBy())){
                throw new InvalidRequestException("Note for the interview Already exists");
            }
            val interview =  RecruitmentApplicantInterview.fromCommand(createInterview);
            interview.setApplicant(applicant);
            return interview;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentApplicantInterview update(CreateInterview updateInterview) {
        try{
            val interview = findById(updateInterview.getId());
            if(recruitmentApplicantInterviewRepository.existsByApplicantIdAndCreatedByAndIdIsNot(updateInterview.getApplicant(),updateInterview.getCreatedBy(), updateInterview.getId())){
                throw new InvalidRequestException("Experience Already exists");
            }
            interview.update(updateInterview);
            return recruitmentApplicantInterviewRepository.save(interview);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<RecruitmentApplicantInterview> getEntityClass() {
        return null;
    }
}
 