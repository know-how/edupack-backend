package com.edupack.propertymanagement.services.commands;

import java.time.LocalDate;

public record ReconnectionCommand(
        LocalDate reconnectionDate,
        String notes,
        String authorisationProof) {
}
