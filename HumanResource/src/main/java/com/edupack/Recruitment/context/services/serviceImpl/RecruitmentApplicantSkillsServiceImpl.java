package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantSkills;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantSkillsRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentApplicantSkillsService;
import com.edupack.Recruitment.context.services.commands.CreateSkills;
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
public class RecruitmentApplicantSkillsServiceImpl extends DomainServiceImpl<RecruitmentApplicantSkills, CreateSkills, CreateSkills>
implements RecruitmentApplicantSkillsService {
    /* Created by knowhow on 3/3/2023 */

    private final RecruitmentApplicantSkillsRepository recruitmentApplicantSkillsRepository;
    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;

    public RecruitmentApplicantSkillsServiceImpl(RecruitmentApplicantSkillsRepository recruitmentApplicantSkillsRepository, RecruitmentApplicantDetailService recruitmentApplicantDetailService) {
        super(recruitmentApplicantSkillsRepository);
        this.recruitmentApplicantSkillsRepository = recruitmentApplicantSkillsRepository;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
    }

    @Override
    public RecruitmentApplicantSkills create(CreateSkills createSkills) {
        try {
            val application = recruitmentApplicantDetailService.findById(createSkills.getApplicant());
            if(recruitmentApplicantSkillsRepository.existsBySkillAndApplicantId(createSkills.getSkill(), createSkills.getApplicant())){
                throw new InvalidRequestException("Education already exists");
            }
            val skill = RecruitmentApplicantSkills.fromCommand(createSkills);
            skill.setApplicant(application);
            return recruitmentApplicantSkillsRepository.save(skill);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentApplicantSkills update(CreateSkills updateSkills) {
        try {
//            validate(updateApplicant);
            if(recruitmentApplicantSkillsRepository.existsBySkillAndIdIsNot(updateSkills.getSkill(), updateSkills.getId())){
                throw new InvalidRequestException("Certificate already exists");
            }
            val skill = findById(updateSkills.getId());
            skill.update(updateSkills);
            return recruitmentApplicantSkillsRepository.save(skill);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<RecruitmentApplicantSkills> getEntityClass() {
        return null;
    }
}
 