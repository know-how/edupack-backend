package com.edupack.procurement.services.commands;

import java.time.LocalDate;

public record AddSupplierDocumentCommand(
        String documentType,
        String documentUrl,
        LocalDate validUntil) {
}
