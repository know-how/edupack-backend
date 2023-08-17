package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.models.RecruitmentApplicantExperience;
import com.edupack.Recruitment.context.repositories.RecruitmentApplicantExperienceRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentApplicantExperienceService;
import com.edupack.Recruitment.context.services.commands.CreateExperience;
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
public class RecruitmentApplicantExperienceServiceImpl extends DomainServiceImpl<RecruitmentApplicantExperience, CreateExperience, CreateExperience>
implements RecruitmentApplicantExperienceService {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantExperienceRepository recruitmentApplicantExperienceRepository;
    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;

    public RecruitmentApplicantExperienceServiceImpl(RecruitmentApplicantExperienceRepository recruitmentApplicantExperienceRepository, RecruitmentApplicantDetailService recruitmentApplicantDetailService) {
        super(recruitmentApplicantExperienceRepository);
        this.recruitmentApplicantExperienceRepository = recruitmentApplicantExperienceRepository;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
    }


    @Override
    public RecruitmentApplicantExperience create(CreateExperience createExperience) {
        try {
            val applicant = recruitmentApplicantDetailService.findById(createExperience.getApplicant());
            if(recruitmentApplicantExperienceRepository.existsByCompanyAndApplicantId(createExperience.getCompany(), createExperience.getApplicant())){
                throw new InvalidRequestException("Experience Already exists");
            }
            val experience =  RecruitmentApplicantExperience.fromCommands(createExperience);
            experience.setApplicant(applicant);
            return experience;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentApplicantExperience update(CreateExperience updateExperience) {
        try{
            val experience = findById(updateExperience.getId());
            if(recruitmentApplicantExperienceRepository.existsByCompanyAndApplicantIdAndIdIsNot(updateExperience.getCompany(),updateExperience.getApplicant(), updateExperience.getId())){
                throw new InvalidRequestException("Experience Already exists");
            }
            experience.update(updateExperience);
            return recruitmentApplicantExperienceRepository.save(experience);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<RecruitmentApplicantExperience> getEntityClass() {
        return null;
    }
}
 