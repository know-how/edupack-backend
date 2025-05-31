package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantInterview;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantDetailRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantInterviewRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentJobVacantRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentApplicantInterviewService;
import com.edupack.Recruitment.context.services.commands.CreateInterview;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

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
    private final RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository;
    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;
    private final RecruitmentJobVacantRepository recruitmentJobVacantRepository;

    public RecruitmentApplicantInterviewServiceImpl(
            RecruitmentApplicantInterviewRepository recruitmentApplicantInterviewRepository,
            RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository, HumanResourceEmployeeRepository humanResourceEmployeeRepository, RecruitmentJobVacantRepository recruitmentJobVacantRepository) {
        super(recruitmentApplicantInterviewRepository);
        this.recruitmentApplicantInterviewRepository = recruitmentApplicantInterviewRepository;
        this.recruitmentApplicantDetailRepository = recruitmentApplicantDetailRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
        this.recruitmentJobVacantRepository = recruitmentJobVacantRepository;
    }

    @Override
    public RecruitmentApplicantInterview create(CreateInterview createInterview) {
        try {
            if (recruitmentApplicantInterviewRepository.existsByApplicantIdAndEmployeeIdAndVacantId(createInterview.getApplicant(),createInterview.getEmployee(), createInterview.getSelectedVacancyId())){
                throw new InvalidRequestException("You have already passed your view for this interview");
            }
            val applicant = recruitmentApplicantDetailRepository.findById(createInterview.getApplicant())
                    .orElseThrow(() -> new InvalidRequestException("Applicant not found"));
            val vacant = recruitmentJobVacantRepository.findById(createInterview.getSelectedVacancyId())
                    .orElseThrow(() -> new InvalidRequestException("Vcant not found"));
            val employee = humanResourceEmployeeRepository.findById(createInterview.getEmployee())
                    .orElseThrow(() -> new InvalidRequestException("Employee not found"));
            if(recruitmentApplicantInterviewRepository.existsByApplicantIdAndEmployeeIdAndVacantId(createInterview.getApplicant(), createInterview.getEmployee(), createInterview.getSelectedVacancyId())){
                throw new InvalidRequestException("Note  for the interview review Already exists");
            }

            val interview =  RecruitmentApplicantInterview.fromCommand(createInterview);
            interview.setApplicant(applicant);
            interview.setVacant(vacant);
            interview.setEmployee(employee);
            return recruitmentApplicantInterviewRepository.save(interview);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException(ex.getMessage());
        }
    }

    @Override
    public RecruitmentApplicantInterview update(CreateInterview updateInterview) {
        try{
            val interview = findById(updateInterview.getId());
            if(recruitmentApplicantInterviewRepository.existsByApplicantIdAndEmployeeIdAndIdIsNot(updateInterview.getApplicant(),updateInterview.getEmployee(), updateInterview.getId())){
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

    @Override
    public Collection<RecruitmentApplicantInterview> getRecruitmentApplicantInterviews(long applicantId, long vacantId) {
        try{
            return recruitmentApplicantInterviewRepository.findAllByApplicantIdAndVacantId(applicantId, vacantId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
 