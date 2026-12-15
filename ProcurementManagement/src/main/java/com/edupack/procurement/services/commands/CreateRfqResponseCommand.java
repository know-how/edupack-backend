package com.edupack.procurement.services.commands;

import java.time.LocalDate;

public record CreateRfqResponseCommand(
        Long supplierId,
        String quoteUrl,
        LocalDate dateReceived,
        String notes) {
}
