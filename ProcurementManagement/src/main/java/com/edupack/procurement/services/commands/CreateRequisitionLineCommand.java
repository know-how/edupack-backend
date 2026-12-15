package com.edupack.procurement.services.commands;

import java.math.BigDecimal;

public record CreateRequisitionLineCommand(
        String itemSpecification,
        BigDecimal quantity,
        BigDecimal unitCost,
        Long itemUnitId,
        Long unitOfMeasureId,
        String voteCode,
        Integer priority,
        String comments,
        String attachmentPath,
        String fundType,
        Long voteLineId) {
}
