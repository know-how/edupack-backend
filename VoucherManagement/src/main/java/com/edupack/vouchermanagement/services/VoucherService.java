package com.edupack.vouchermanagement.services;

import com.edupack.vouchermanagement.Model.Voucher;
import com.edupack.vouchermanagement.Model.VoucherAttachment;
import com.edupack.vouchermanagement.Model.VoucherBankChange;
import com.edupack.vouchermanagement.Model.VoucherClassification;
import com.edupack.vouchermanagement.Model.VoucherHistory;
import com.edupack.vouchermanagement.services.commands.AddVoucherAttachmentCommand;
import com.edupack.vouchermanagement.services.commands.CreateOrderVoucherCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherClassificationCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherCommand;
import com.edupack.vouchermanagement.services.commands.PayVoucherCommand;
import com.edupack.vouchermanagement.services.commands.RequestVoucherBankChangeCommand;
import com.edupack.vouchermanagement.services.commands.UpdateVoucherClassificationCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VoucherService {

    Voucher createDirect(CreateVoucherCommand command);

    Voucher createFromOrder(CreateOrderVoucherCommand command);

    Page<Voucher> list(Pageable pageable, String status, String search);

    Voucher get(Long id);

    List<VoucherHistory> history(Long id);

    Voucher approve(Long id, String approver, String comment);

    Voucher reject(Long id, String approver, String comment);

    Voucher pay(Long id, PayVoucherCommand command);

    Voucher reverse(Long id, String actor);

    VoucherAttachment addAttachment(Long voucherId, AddVoucherAttachmentCommand command);

    List<VoucherAttachment> listAttachments(Long voucherId);

    VoucherBankChange requestBankChange(Long voucherId, RequestVoucherBankChangeCommand command);

    VoucherBankChange approveBankChange(Long changeId, String approvedBy);

    VoucherBankChange rejectBankChange(Long changeId, String approvedBy);

    List<VoucherClassification> listClassifications(String status);

    VoucherClassification createClassification(CreateVoucherClassificationCommand command);

    VoucherClassification updateClassification(Long id, UpdateVoucherClassificationCommand command);

    void deleteClassification(Long id);

    VoucherDashboard dashboard();
}
