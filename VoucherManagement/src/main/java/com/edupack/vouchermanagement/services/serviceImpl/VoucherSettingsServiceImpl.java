package com.edupack.vouchermanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.vouchermanagement.Model.VoucherStage;
import com.edupack.vouchermanagement.Model.VoucherStageApprover;
import com.edupack.vouchermanagement.Repositories.VoucherStageApproverRepository;
import com.edupack.vouchermanagement.Repositories.VoucherStageRepository;
import com.edupack.vouchermanagement.services.VoucherSettingsService;
import com.edupack.vouchermanagement.services.commands.AddVoucherStageApproverCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherStageCommand;
import com.edupack.vouchermanagement.services.commands.UpdateVoucherStageCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VoucherSettingsServiceImpl implements VoucherSettingsService {

    private static final String DEFAULT_ALLOCATION = "Yes";

    private final VoucherStageRepository stageRepository;
    private final VoucherStageApproverRepository stageApproverRepository;

    @Override
    @Transactional(readOnly = true)
    public List<VoucherStage> listStages() {
        return stageRepository.findByDeletedFalseOrderByPriorityAsc();
    }

    @Override
    public VoucherStage createStage(CreateVoucherStageCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Stage payload is required");
        }
        VoucherStage stage = new VoucherStage();
        stage.setName(requireText(command.name(), "Stage name is required"));
        stage.setPriority(command.priority() == null ? 0 : command.priority());
        stage.setAllocation(normalizeAllocation(command.allocation()));
        stage.setActive(true);
        stage.setDeleted(false);
        return stageRepository.save(stage);
    }

    @Override
    public VoucherStage updateStage(Long id, UpdateVoucherStageCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Stage payload is required");
        }
        VoucherStage stage = requireStage(id);
        if (command.name() != null) {
            stage.setName(requireText(command.name(), "Stage name is required"));
        }
        if (command.priority() != null) {
            stage.setPriority(command.priority());
        }
        if (command.allocation() != null) {
            stage.setAllocation(normalizeAllocation(command.allocation()));
        }
        return stageRepository.save(stage);
    }

    @Override
    public void deleteStage(Long id) {
        VoucherStage stage = requireStage(id);
        stage.setDeleted(true);
        stage.setActive(false);
        stageRepository.save(stage);
    }

    @Override
    public VoucherStageApprover addApprover(Long stageId, AddVoucherStageApproverCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Approver payload is required");
        }
        if (command.employeeId() == null && command.employeeId2() == null) {
            throw new InvalidRequestException("At least one employee id is required");
        }
        VoucherStage stage = requireStage(stageId);
        if (command.employeeId() != null
                && stageApproverRepository.existsByStageIdAndEmployeeId(stageId, command.employeeId())) {
            throw new InvalidRequestException("Employee " + command.employeeId()
                    + " is already an approver for stage " + stageId);
        }
        VoucherStageApprover approver = new VoucherStageApprover();
        approver.setStage(stage);
        approver.setEmployeeId(command.employeeId());
        approver.setEmployeeId2(command.employeeId2());
        approver.setActive(true);
        approver.setDeleted(false);
        return stageApproverRepository.save(approver);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoucherStageApprover> listApprovers(Long stageId) {
        requireStage(stageId);
        return stageApproverRepository.findByStageIdAndDeletedFalseOrderByIdAsc(stageId);
    }

    private VoucherStage requireStage(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Stage id is required");
        }
        VoucherStage stage = stageRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Voucher stage not found: " + id));
        if (stage.isDeleted()) {
            throw new RecordNotFoundException("Voucher stage not found: " + id);
        }
        return stage;
    }

    private String normalizeAllocation(String allocation) {
        return StringUtils.hasText(allocation) ? allocation.trim() : DEFAULT_ALLOCATION;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(message);
        }
        return value.trim();
    }
}
