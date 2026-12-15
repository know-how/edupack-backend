package com.edupack.procurement.services.commands;

import java.math.BigDecimal;

public record AllocateBudgetCommand(
        Long departmentId,
        BigDecimal credit,
        String allocatedBy) {
}
