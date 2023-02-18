package com.edupack.admission.services.serviceImpl;

import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.repositories.HumanResourceEmployeeRepository;
import com.edupack.admission.services.AdmissionStageApproverService;
import com.edupack.admission.services.commands.CreateStageApprover;
import com.edupack.admission.Models.AdmissionStageApprover;
import com.edupack.admission.Repositories.AdmissionStageApproverRepository;
import com.edupack.admission.Repositories.AdmissionStageRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.ServiceImpl
 * @Date 11/11/2022
 */

@Service
@Slf4j
public class AdmissionStageApproverServiceImpl extends DomainServiceImpl<AdmissionStageApprover, CreateStageApprover,CreateStageApprover>
implements AdmissionStageApproverService {
    /* Created by knowhow on 11/11/2022 */

    private final AdmissionStageApproverRepository admissionStageApproverRepository;
    private final AdmissionStageRepository admissionStageRepository;
    private final HumanResourceEmployeeRepository employeeRepository;

    public AdmissionStageApproverServiceImpl(AdmissionStageApproverRepository admissionStageApproverRepository, AdmissionStageRepository admissionStageRepository, HumanResourceEmployeeRepository employeeRepository) {
        super(admissionStageApproverRepository);
        this.admissionStageApproverRepository = admissionStageApproverRepository;
        this.admissionStageRepository = admissionStageRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public AdmissionStageApprover create(CreateStageApprover createStageApprover) {
        validate(createStageApprover);

        val stage = admissionStageRepository.getReferenceById(createStageApprover.getStage());
        val employee = employeeRepository.getReferenceById(createStageApprover.getStage());

        if(admissionStageApproverRepository.idAndEmployee(createStageApprover.getStage(),createStageApprover.getEmployee())){
            throw new InvalidRequestException("Approver already exist");
        }

        val approver = AdmissionStageApprover.fromCommand(createStageApprover);

        approver.setStage(stage);
        approver.setEmployee((List<HumanResourceEmployee>) employee);

        return admissionStageApproverRepository.save(approver);
    }

    @Override
    public AdmissionStageApprover update(CreateStageApprover updateStageApprover) {
        validate(updateStageApprover);

//        val programExists = admissionProgramRepository.existsByNameAndIdIsNot(updateProgramCommand.getName(), updateProgramCommand.getId());
//
//        if(programExists){
//            throw new InvalidRequestException("Another program with same name already exists");
//        }

        val approver = findById(updateStageApprover.getId());

        approver.update(updateStageApprover);

        return approver;
    }

    @Override
    protected Class<AdmissionStageApprover> getEntityClass() {
        return null;
    }
}
 