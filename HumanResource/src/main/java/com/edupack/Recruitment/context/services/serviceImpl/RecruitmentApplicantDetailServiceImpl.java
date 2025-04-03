package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.*;
import com.edupack.Recruitment.context.Repositories.*;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import com.edupack.Recruitment.context.services.commands.CreateEducation;
import com.edupack.Recruitment.context.services.commands.CreateExperience;
import com.edupack.Recruitment.context.services.commands.CreateSkills;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.serviceImpl
 * @Date 15/11/2022
 */
@Slf4j
@Service
public class RecruitmentApplicantDetailServiceImpl extends DomainServiceImpl<RecruitmentApplicantDetail, CreateApplicant, CreateApplicant>
implements RecruitmentApplicantDetailService {
    /* Created by knowhow on 15/11/2022 */

    private final RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository;
    private final RecruitmentJobVacantRepository recruitmentJobVacantRepository;
    private final RecruitmentApplicantSkillsRepository recruitmentApplicantSkillsRepository;
    private final RecruitmentApplicantExperienceRepository recruitmentApplicantExperienceRepository;
    private final RecruitmentApplicantEducationRepository recruitmentApplicantEducationRepository;
    private final RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository;
    private final RecruitmentApplicantJobVacantStageRepository recruitmentApplicantJobVacantStageRepository;

    public RecruitmentApplicantDetailServiceImpl(RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository,
                                                 RecruitmentJobVacantRepository recruitmentJobVacantRepository,
                                                 RecruitmentApplicantSkillsRepository recruitmentApplicantSkillsRepository,
                                                 RecruitmentApplicantExperienceRepository recruitmentApplicantExperienceRepository,
                                                 RecruitmentApplicantEducationRepository recruitmentApplicantEducationRepository,
                                                 RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository, RecruitmentApplicantJobVacantStageRepository recruitmentApplicantJobVacantStageRepository
    ) {
        super(recruitmentApplicantDetailRepository);
        this.recruitmentApplicantDetailRepository = recruitmentApplicantDetailRepository;
        this.recruitmentJobVacantRepository = recruitmentJobVacantRepository;
        this.recruitmentApplicantSkillsRepository = recruitmentApplicantSkillsRepository;
        this.recruitmentApplicantExperienceRepository = recruitmentApplicantExperienceRepository;
        this.recruitmentApplicantEducationRepository = recruitmentApplicantEducationRepository;
        this.recruitmentApplicantApprovalStageRepository = recruitmentApplicantApprovalStageRepository;
        this.recruitmentApplicantJobVacantStageRepository = recruitmentApplicantJobVacantStageRepository;
    }

    @Override
    public RecruitmentApplicantDetail create(CreateApplicant createApplicant) {
        try {
//            validate(createApplicant);
            List<RecruitmentApplicantEducation> educations = new ArrayList<>();
            List<RecruitmentApplicantSkill> skills = new ArrayList<>();
            List<RecruitmentApplicantExperience> experiences = new ArrayList<>();

            val vacant = recruitmentJobVacantRepository.findById(createApplicant.getVacant())
                    .orElseThrow(()->new InvalidRequestException("Job vacant not found"));


            val firstStage = recruitmentApplicantApprovalStageRepository.min();
            val stage = recruitmentApplicantApprovalStageRepository.findByPriority(firstStage)
                    .orElseThrow(() -> new InvalidRequestException("stage not found"));
            if(recruitmentApplicantDetailRepository.existsByEmailAndVacanciesId(createApplicant.getEmail(),createApplicant.getVacant())){
                throw new InvalidRequestException("Application already exists");
            }
            val applicantDetail = RecruitmentApplicantDetail.fromCommand(createApplicant);
//            applicantDetail.setStage(stage);
            applicantDetail.setVacancies(Arrays.asList(vacant));

            val persistedApplicantDetail = recruitmentApplicantDetailRepository.save(applicantDetail);

            for (CreateEducation createEducation : createApplicant.getEducations() ){
                if(recruitmentApplicantEducationRepository.existsBySchoolAndApplicantId(createEducation.getSchool(), persistedApplicantDetail.getId())){
                    throw new InvalidRequestException("Education already exists");
                }
                val education = RecruitmentApplicantEducation.fromCommand(createEducation);
                education.setApplicant(persistedApplicantDetail);

                val persistedEducation =  recruitmentApplicantEducationRepository.save(education);
                educations.add(persistedEducation);
            }
            for (CreateSkills createSkills : createApplicant.getSkills() ){
                if(recruitmentApplicantSkillsRepository.existsBySkillAndApplicantId(createSkills.getSkill(), persistedApplicantDetail.getId())){
                    throw new InvalidRequestException("skill already exists");
                }
                val skill = RecruitmentApplicantSkill.fromCommand(createSkills);
                skill.setApplicant(persistedApplicantDetail);
                val persistedSkill = recruitmentApplicantSkillsRepository.save(skill);
                skills.add(persistedSkill);
            }

            for (CreateExperience createExperience : createApplicant.getExperiences() ){
                if(recruitmentApplicantExperienceRepository.existsByCompanyAndApplicantId(createExperience.getCompany(), persistedApplicantDetail.getId())){
                    throw new InvalidRequestException("Experience Already exists");
                }
                val experience =  RecruitmentApplicantExperience.fromCommands(createExperience);
                experience.setApplicant(persistedApplicantDetail);
                val persistedExperience = recruitmentApplicantExperienceRepository.save(experience);
                experiences.add(persistedExperience);
            }

            persistedApplicantDetail.setExperiences(experiences);
            persistedApplicantDetail.setEducations(educations);
            persistedApplicantDetail.setSkills(skills);

            RecruitmentApplicantJobVacantStage recruitmentApplicantJobVacantStage = new RecruitmentApplicantJobVacantStage();
            recruitmentApplicantJobVacantStage.setApplicantDetail(persistedApplicantDetail);
            recruitmentApplicantJobVacantStage.setStage(stage);
            recruitmentApplicantJobVacantStage.setVacant(vacant);
            recruitmentApplicantJobVacantStageRepository.save(recruitmentApplicantJobVacantStage);

            return recruitmentApplicantDetailRepository.save(persistedApplicantDetail);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentApplicantDetail update(CreateApplicant updateApplicant) {
        try {
//            validate(updateApplicant);
            if(recruitmentApplicantDetailRepository.existsByEmailAndIdIsNot(updateApplicant.getEmail(), updateApplicant.getId())){
                throw new InvalidRequestException("Applicant with that email already exists");
            }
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

    @Override
    public RecruitmentApplicantDetail applyForManagerVacant(long applicantId, long vacantId) {
        try {
//            validate(updateApplicant);
//            if(recruitmentApplicantDetailRepository.existsByEmailAndIdIsNot(updateApplicant.getEmail(), updateApplicant.getId())){
//                throw new InvalidRequestException("Applicant with that email already exists");
//            }
            val applicant = findById(applicantId);
            val vacant = recruitmentJobVacantRepository.findById(vacantId)
                    .orElseThrow(()->new RuntimeException("Vacant not found"));
            applicant.updateVacant(vacant);

            val firstStage = recruitmentApplicantApprovalStageRepository.min();
            val stage = recruitmentApplicantApprovalStageRepository.findByPriority(firstStage)
                    .orElseThrow(() -> new InvalidRequestException("stage not found"));

            RecruitmentApplicantJobVacantStage recruitmentApplicantJobVacantStage = new RecruitmentApplicantJobVacantStage();
            recruitmentApplicantJobVacantStage.setApplicantDetail(applicant);
            recruitmentApplicantJobVacantStage.setStage(stage);
            recruitmentApplicantJobVacantStage.setVacant(vacant);

            recruitmentApplicantJobVacantStageRepository.save(recruitmentApplicantJobVacantStage);

            return recruitmentApplicantDetailRepository.save(applicant);
        } catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");

        }
    }

    @Override
    public RecruitmentApplicantDetail findByNationalId(String nationalId) {
        try {
            return recruitmentApplicantDetailRepository.findByNationalId(nationalId);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error getting record");
        }
    }
}
 