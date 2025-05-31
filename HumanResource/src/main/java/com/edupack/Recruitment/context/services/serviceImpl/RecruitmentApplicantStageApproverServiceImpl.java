package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantStageApprover;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantApprovalStageRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantStageApproverRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantApprovalStageService;
import com.edupack.Recruitment.context.services.RecruitmentApplicantStageApproverService;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentStageApprover;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.serviceImpl
 * @Date 5/3/2023
 */
@Slf4j
@Service
public class RecruitmentApplicantStageApproverServiceImpl extends DomainServiceImpl<RecruitmentApplicantStageApprover, CreateRecruitmentStageApprover, CreateRecruitmentStageApprover>
implements RecruitmentApplicantStageApproverService {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantStageApproverRepository recruitmentApplicantStageApproverRepository;
    private final RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository;
    private  final HumanResourceEmployeeRepository humanResourceEmployeeRepository;

    public RecruitmentApplicantStageApproverServiceImpl(
            RecruitmentApplicantStageApproverRepository recruitmentApplicantStageApproverRepository,
            RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository,
            HumanResourceEmployeeRepository humanResourceEmployeeRepository
            ) {
        super(recruitmentApplicantStageApproverRepository);
        this.recruitmentApplicantStageApproverRepository = recruitmentApplicantStageApproverRepository;
        this.recruitmentApplicantApprovalStageRepository = recruitmentApplicantApprovalStageRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
    }

    @Override
    public RecruitmentApplicantStageApprover create(CreateRecruitmentStageApprover createRecruitmentStageApprover) {
        try{
            val approver = humanResourceEmployeeRepository.findById(createRecruitmentStageApprover.getApprover())
                    .orElseThrow(()->new RecordNotFoundException("The selected Approver is not found in database"));
            val stage = recruitmentApplicantApprovalStageRepository.findById(createRecruitmentStageApprover.getStage())
                    .orElseThrow(()->new RecordNotFoundException("Stage not found in database"));
            RecruitmentApplicantStageApprover recruitmentApplicantStageApprover =new RecruitmentApplicantStageApprover();
            recruitmentApplicantStageApprover.setApprover(approver);
            recruitmentApplicantStageApprover.setStage(stage);
            System.out.println(recruitmentApplicantStageApprover);
            return recruitmentApplicantStageApproverRepository.save(recruitmentApplicantStageApprover);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public RecruitmentApplicantStageApprover update(CreateRecruitmentStageApprover createRecruitmentStageApprover) {
        return null;
    }

    public void delete(Long id) {
        if(!recruitmentApplicantStageApproverRepository.existsById(id)){
            throw new EntityNotFoundException("Approver with id " + id + " not found");
        }
        recruitmentApplicantStageApproverRepository.deleteById(id);
    }

    @Override
    protected Class<RecruitmentApplicantStageApprover> getEntityClass() {
        return null;
    }

    @Override
    public List<RecruitmentApplicantStageApprover> batchCreate(List<CreateRecruitmentStageApprover> approvers) {
        try{
            if (approvers == null || approvers.isEmpty()) {
                throw new InvalidRequestException("No approver found");
            }
            List<RecruitmentApplicantStageApprover> entities = approvers.stream()
                    .map(this::convertToEntity)
                    .collect(Collectors.toList());

            // Save all the entities at once
            return recruitmentApplicantStageApproverRepository.saveAll(entities);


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
            recruitmentApplicantStageApproverRepository.deleteByStageIdAndApprover(stageId, approver);
            return "Successfully deleted approver  " + employee.getFirstname() + " " + employee.getLastname();
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            throw new InvalidRequestException(ex.getMessage());
        }
    }

    private RecruitmentApplicantStageApprover convertToEntity(CreateRecruitmentStageApprover createApprover) {

        val approver = humanResourceEmployeeRepository.findById(createApprover.getApprover())
                .orElseThrow(()->new RecordNotFoundException("Approver not found in database"));
        val stage = recruitmentApplicantApprovalStageRepository.findById(createApprover.getStage())
                .orElseThrow(()->new RecordNotFoundException("Stage not found in database"));

        RecruitmentApplicantStageApprover recruitmentApplicantStageApprover =new RecruitmentApplicantStageApprover();
        recruitmentApplicantStageApprover.setApprover(approver);
        recruitmentApplicantStageApprover.setStage(stage);
        return recruitmentApplicantStageApprover;
    }
}
 