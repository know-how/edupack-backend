package com.edupack.procurement.services.commands;

import java.math.BigDecimal;

public record UpdateProcurementConfigurationCommand(
        BigDecimal goodsThreshold,
        BigDecimal constructionThreshold,
        BigDecimal servicesThreshold,
        Integer holdThreshold) {
}
