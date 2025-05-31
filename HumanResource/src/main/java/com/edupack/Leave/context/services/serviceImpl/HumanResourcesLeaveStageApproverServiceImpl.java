package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Leave.context.Models.HumanResourceLeaveStageApprover;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApprovalStageRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveStageApproverRepository;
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
public class HumanResourcesLeaveStageApproverServiceImpl extends DomainServiceImpl<HumanResourceLeaveStageApprover, CreateLeaveStageApprover,CreateLeaveStageApprover> implements
        HumanResourcesLeaveStageApproverService {

    private final HumanResourceLeaveStageApproverRepository humanResourceLeaveStageApproverRepository;
    private final HumanResourceLeaveApprovalStageRepository humanResourceLeaveApprovalStageRepository;
    private  final HumanResourceEmployeeRepository humanResourceEmployeeRepository;

    public HumanResourcesLeaveStageApproverServiceImpl(
            HumanResourceLeaveStageApproverRepository humanResourceLeaveStageApproverRepository, HumanResourceLeaveApprovalStageRepository humanResourceLeaveApprovalStageRepository, HumanResourceEmployeeRepository humanResourceEmployeeRepository
    ) {
        super(humanResourceLeaveStageApproverRepository);
        this.humanResourceLeaveStageApproverRepository = humanResourceLeaveStageApproverRepository;
        this.humanResourceLeaveApprovalStageRepository = humanResourceLeaveApprovalStageRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
    }

    @Override
    public HumanResourceLeaveStageApprover create(CreateLeaveStageApprover createLeaveStageApprover) {
        try{
            val approver = humanResourceEmployeeRepository.findById(createLeaveStageApprover.getApprover())
                    .orElseThrow(() -> new RecordNotFoundException("Employee to approve is not found"));
            val stage = humanResourceLeaveApprovalStageRepository.findById(createLeaveStageApprover.getStage())
                    .orElseThrow(() -> new RecordNotFoundException("Leave stage to approve is not found"));
            HumanResourceLeaveStageApprover humanResourceLeaveStageApprover =new HumanResourceLeaveStageApprover();
            humanResourceLeaveStageApprover.setApprover(approver);
            humanResourceLeaveStageApprover.setStage(stage);
            return humanResourceLeaveStageApproverRepository.save(humanResourceLeaveStageApprover);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HumanResourceLeaveStageApprover update(CreateLeaveStageApprover createLeaveStageApprover) {
        return null;
    }

    @Override
    protected Class<HumanResourceLeaveStageApprover> getEntityClass() {
        return null;
    }

    @Override
    public List<HumanResourceLeaveStageApprover> batchCreate(List<CreateLeaveStageApprover> approvers) {
        try{

            if (approvers == null || approvers.isEmpty()) {
                throw new InvalidRequestException("No approver found");
            }
            System.out.println(approvers.toString());
            List<HumanResourceLeaveStageApprover> entities = approvers.stream()
                    .map(this::convertToEntity)
                    .collect(Collectors.toList());

            System.out.println(entities.toString());

            // Save all the entities at once
            return null;
//            return humanResourceLeaveStageApproverRepository.saveAll(entities);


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
            humanResourceLeaveStageApproverRepository.deleteByStageIdAndApprover(stageId, approver);
            return "Successfully deleted approver  " + employee.getFirstname() + " " + employee.getLastname();
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            throw new InvalidRequestException(ex.getMessage());
        }
    }

    private HumanResourceLeaveStageApprover convertToEntity(CreateLeaveStageApprover createApprover) {

        val approver = humanResourceEmployeeRepository.findById(createApprover.getApprover())
                .orElseThrow(()->new RecordNotFoundException("Approver not found in database"));
        val stage = humanResourceLeaveApprovalStageRepository.findById(createApprover.getStage())
                .orElseThrow(()->new RecordNotFoundException("Stage not found in database"));

        HumanResourceLeaveStageApprover humanResourceLeaveStageApprover =new HumanResourceLeaveStageApprover();
        humanResourceLeaveStageApprover.setApprover(approver);
        humanResourceLeaveStageApprover.setStage(stage);
        return humanResourceLeaveStageApprover;
    }
}
