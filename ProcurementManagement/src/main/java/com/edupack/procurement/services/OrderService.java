package com.edupack.procurement.services;

import com.edupack.procurement.Model.ProcurementOrderAttachment;
import com.edupack.procurement.Model.ProcurementOrderCondition;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import com.edupack.procurement.Model.ProcurementOrderHistory;
import com.edupack.procurement.Model.ProcurementOrderLine;
import com.edupack.procurement.services.commands.CreateOrderAttachmentCommand;
import com.edupack.procurement.services.commands.CreateOrderConditionCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {

    Page<ProcurementOrderHeader> findAll(Pageable pageable);

    ProcurementOrderHeader findById(Long id);

    List<ProcurementOrderLine> findLines(Long orderId);

    ProcurementOrderHeader submitToVoucher(Long id);

    ProcurementOrderHeader cancel(Long id);

    ProcurementOrderCondition addCondition(Long orderId, CreateOrderConditionCommand command);

    List<ProcurementOrderCondition> findConditions(Long orderId);

    ProcurementOrderAttachment addAttachment(Long orderId, CreateOrderAttachmentCommand command);

    List<ProcurementOrderAttachment> findAttachments(Long orderId);

    List<ProcurementOrderHistory> findHistory(Long orderId);
}
