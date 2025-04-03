package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantJobVacantStage;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantJobVacantStageRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantJobVacantStageService;
import com.edupack.Recruitment.context.services.commands.CreateApplicantVacantStage;
import com.edupack.commons.service.DomainServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.services.serviceImpl
 * @DATE : 03/18/2025
 */
@Service
public class RecruitmentApplicantJobVacantStageServiceImpl extends DomainServiceImpl<RecruitmentApplicantJobVacantStage, CreateApplicantVacantStage, CreateApplicantVacantStage> implements
        RecruitmentApplicantJobVacantStageService {

    private final RecruitmentApplicantJobVacantStageRepository recruitmentApplicantJobVacantStageRepository;

    public RecruitmentApplicantJobVacantStageServiceImpl(RecruitmentApplicantJobVacantStageRepository recruitmentApplicantJobVacantStageRepository) {
        super(recruitmentApplicantJobVacantStageRepository);
        this.recruitmentApplicantJobVacantStageRepository = recruitmentApplicantJobVacantStageRepository;
    }

    @Override
    protected Class<RecruitmentApplicantJobVacantStage> getEntityClass() {
        return null;
    }

    @Override
    public RecruitmentApplicantJobVacantStage create(CreateApplicantVacantStage createApplicantVacantStage) {
        return null;
    }

    @Override
    public RecruitmentApplicantJobVacantStage update(CreateApplicantVacantStage createApplicantVacantStage) {
        return null;
    }
}
