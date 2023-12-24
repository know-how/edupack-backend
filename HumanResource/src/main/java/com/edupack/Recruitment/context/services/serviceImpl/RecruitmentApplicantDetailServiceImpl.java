package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantDetailRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentJobVacantService;
import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Arrays;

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
    private final RecruitmentJobVacantService recruitmentJobVacantService;

    public RecruitmentApplicantDetailServiceImpl(RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository, RecruitmentJobVacantService recruitmentJobVacantService) {
        super(recruitmentApplicantDetailRepository);
        this.recruitmentApplicantDetailRepository = recruitmentApplicantDetailRepository;
        this.recruitmentJobVacantService = recruitmentJobVacantService;
    }

    @Override
    public RecruitmentApplicantDetail create(CreateApplicant createApplicant) {
        try {
//            validate(createApplicant);
            val vacant = recruitmentJobVacantService.findById(createApplicant.getVacant());
            if(recruitmentApplicantDetailRepository.existsByEmailAndVacantId(createApplicant.getEmail(),createApplicant.getVacant())){
                throw new InvalidRequestException("Application already exists");
            }
            val applicantDetail = RecruitmentApplicantDetail.fromCommand(createApplicant);
            applicantDetail.setVacant(Arrays.asList(vacant));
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
            val vacant = recruitmentJobVacantService.findById(vacantId);
            applicant.updateVacant(vacant);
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
 