package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveTypeApplicantStage;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeApplicantStageRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeApplicantStageService;
import com.edupack.Leave.context.services.commands.CreateLeaveTypeApplicantStage;
import com.edupack.commons.service.DomainServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services.serviceImpl
 * @DATE : 05/27/2025
 */
@Service
public class HumanResourceLeaveTypeApplicantStageServiceImpl extends DomainServiceImpl<HumanResourceLeaveTypeApplicantStage, CreateLeaveTypeApplicantStage,CreateLeaveTypeApplicantStage> implements
        HumanResourceLeaveTypeApplicantStageService {

    private final HumanResourceLeaveTypeApplicantStageRepository humanResourceLeaveTypeApplicantStageRepository;

    public HumanResourceLeaveTypeApplicantStageServiceImpl(HumanResourceLeaveTypeApplicantStageRepository humanResourceLeaveTypeApplicantStageRepository) {
        super(humanResourceLeaveTypeApplicantStageRepository);
        this.humanResourceLeaveTypeApplicantStageRepository = humanResourceLeaveTypeApplicantStageRepository;
    }
    @Override
    protected Class<HumanResourceLeaveTypeApplicantStage> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceLeaveTypeApplicantStage create(CreateLeaveTypeApplicantStage createLeaveTypeApplicantStage) {
        return null;
    }

    @Override
    public HumanResourceLeaveTypeApplicantStage update(CreateLeaveTypeApplicantStage createLeaveTypeApplicantStage) {
        return null;
    }
}
