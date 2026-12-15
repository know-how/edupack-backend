package com.edupack.vouchermanagement.services;

import com.edupack.vouchermanagement.Model.VoucherStage;
import com.edupack.vouchermanagement.Model.VoucherStageApprover;
import com.edupack.vouchermanagement.services.commands.AddVoucherStageApproverCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherStageCommand;
import com.edupack.vouchermanagement.services.commands.UpdateVoucherStageCommand;

import java.util.List;

public interface VoucherSettingsService {

    List<VoucherStage> listStages();

    VoucherStage createStage(CreateVoucherStageCommand command);

    VoucherStage updateStage(Long id, UpdateVoucherStageCommand command);

    void deleteStage(Long id);

    VoucherStageApprover addApprover(Long stageId, AddVoucherStageApproverCommand command);

    List<VoucherStageApprover> listApprovers(Long stageId);
}
