package com.edupack.propertymanagement.services.commands;

import java.time.LocalDate;

public record DisconnectionCommand(
        LocalDate disconnectionDate,
        String reason,
        String serviceType,
        String reconnectionCondition) {
}
