package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantEducation;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantEducationRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentApplicantEducationService;
import com.edupack.Recruitment.context.services.commands.CreateEducation;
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
public class RecruitmentApplicantEducationServiceImpl extends DomainServiceImpl<RecruitmentApplicantEducation, CreateEducation, CreateEducation>
        implements RecruitmentApplicantEducationService {
    /* Created by knowhow on 3/3/2023 */

    private final RecruitmentApplicantEducationRepository recruitmentApplicantEducationRepository;
    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;

    public RecruitmentApplicantEducationServiceImpl(RecruitmentApplicantEducationRepository recruitmentApplicantEducationRepository, RecruitmentApplicantDetailService recruitmentApplicantDetailService) {
        super(recruitmentApplicantEducationRepository);
        this.recruitmentApplicantEducationRepository = recruitmentApplicantEducationRepository;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
    }


    @Override
    public RecruitmentApplicantEducation create(CreateEducation createEducation) {
        try {
            val application = recruitmentApplicantDetailService.findById(createEducation.getApplicant());
            if(recruitmentApplicantEducationRepository.existsBySchoolAndApplicantId(createEducation.getSchool(), createEducation.getApplicant())){
                throw new InvalidRequestException("Education already exists");
            }
            val education = RecruitmentApplicantEducation.fromCommand(createEducation);
            education.setApplicant(application);
            return recruitmentApplicantEducationRepository.save(education);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentApplicantEducation update(CreateEducation updateEducation) {
        try {
//            validate(updateApplicant);
            if(recruitmentApplicantEducationRepository.existsBySchoolAndIdIsNot(updateEducation.getSchool(), updateEducation.getId())){
                throw new InvalidRequestException("Education already exists");
            }
            val education = findById(updateEducation.getId());
            education.update(updateEducation);
            return recruitmentApplicantEducationRepository.save(education);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<RecruitmentApplicantEducation> getEntityClass() {
        return null;
    }
}
 