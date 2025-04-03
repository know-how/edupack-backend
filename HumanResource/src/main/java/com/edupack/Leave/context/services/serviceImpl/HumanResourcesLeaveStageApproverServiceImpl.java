package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Leave.context.Models.HumanResourcesLeaveStageApprover;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApprovalStageRepository;
import com.edupack.Leave.context.Repositories.HumanResourcesLeaveStageApproverRepository;
import com.edupack.Leave.context.services.HumanResourcesLeaveStageApproverService;
import com.edupack.Leave.context.services.commands.CreateLeaveStageApprover;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 15/09/2023
 */
@Service
@Slf4j
public class HumanResourcesLeaveStageApproverServiceImpl extends DomainServiceImpl<HumanResourcesLeaveStageApprover, CreateLeaveStageApprover,CreateLeaveStageApprover> implements
        HumanResourcesLeaveStageApproverService {

    private final HumanResourcesLeaveStageApproverRepository humanResourcesLeaveStageApproverRepository;
    private final HumanResourceLeaveApprovalStageRepository humanResourceLeaveApprovalStageRepository;
    private  final HumanResourceEmployeeRepository humanResourceEmployeeRepository;

    public HumanResourcesLeaveStageApproverServiceImpl(
            HumanResourcesLeaveStageApproverRepository humanResourcesLeaveStageApproverRepository, HumanResourceLeaveApprovalStageRepository humanResourceLeaveApprovalStageRepository, HumanResourceEmployeeRepository humanResourceEmployeeRepository
    ) {
        super(humanResourcesLeaveStageApproverRepository);
        this.humanResourcesLeaveStageApproverRepository = humanResourcesLeaveStageApproverRepository;
        this.humanResourceLeaveApprovalStageRepository = humanResourceLeaveApprovalStageRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
    }

    @Override
    public HumanResourcesLeaveStageApprover create(CreateLeaveStageApprover createLeaveStageApprover) {
        try{
            val approver = humanResourceEmployeeRepository.findById(createLeaveStageApprover.getApprover())
                    .orElseThrow(() -> new RecordNotFoundException("Employee to approve is not found"));
            val stage = humanResourceLeaveApprovalStageRepository.findById(createLeaveStageApprover.getStage())
                    .orElseThrow(() -> new RecordNotFoundException("Leave stage to approve is not found"));
            HumanResourcesLeaveStageApprover humanResourcesLeaveStageApprover =new HumanResourcesLeaveStageApprover();
            humanResourcesLeaveStageApprover.setApprover(approver);
            humanResourcesLeaveStageApprover.setStage(stage);
            return humanResourcesLeaveStageApproverRepository.save(humanResourcesLeaveStageApprover);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HumanResourcesLeaveStageApprover update(CreateLeaveStageApprover createLeaveStageApprover) {
        return null;
    }

    @Override
    protected Class<HumanResourcesLeaveStageApprover> getEntityClass() {
        return null;
    }

    @Override
    public List<HumanResourcesLeaveStageApprover> batchCreate(List<CreateLeaveStageApprover> approvers) {
        try{
            if (approvers == null || approvers.isEmpty()) {
                throw new InvalidRequestException("No approver found");
            }
            List<HumanResourcesLeaveStageApprover> entities = approvers.stream()
                    .map(this::convertToEntity)
                    .collect(Collectors.toList());

            // Save all the entities at once
            return humanResourcesLeaveStageApproverRepository.saveAll(entities);


        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }


    @Override
    public String removeApprover(long stageId, long approver) {
        try{
            val employee = humanResourceEmployeeRepository.findById(approver)
                    .orElseThrow(()->new RecordNotFoundException("Approver not found in database"));
            humanResourcesLeaveStageApproverRepository.deleteByStageIdAndApprover(stageId, approver);
            return "Successfully deleted approver  " + employee.getFirstname() + " " + employee.getLastname();
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            throw new InvalidRequestException(ex.getMessage());
        }
    }

    private HumanResourcesLeaveStageApprover convertToEntity(CreateLeaveStageApprover createApprover) {

        val approver = humanResourceEmployeeRepository.findById(createApprover.getApprover())
                .orElseThrow(()->new RecordNotFoundException("Approver not found in database"));
        val stage = humanResourceLeaveApprovalStageRepository.findById(createApprover.getStage())
                .orElseThrow(()->new RecordNotFoundException("Stage not found in database"));

        HumanResourcesLeaveStageApprover humanResourcesLeaveStageApprover =new HumanResourcesLeaveStageApprover();
        humanResourcesLeaveStageApprover.setApprover(approver);
        humanResourcesLeaveStageApprover.setStage(stage);
        return humanResourcesLeaveStageApprover;
    }
}
