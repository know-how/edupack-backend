package com.edupack.procurement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateRequisitionCommand(
        LocalDate requisitionDate,
        Long departmentId,
        String requester,
        String notes,
        List<CreateRequisitionLineCommand> lines,
        Long budgetId) {
}
