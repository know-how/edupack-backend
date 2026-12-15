package com.edupack.procurement.services.commands;

import java.time.LocalDate;
import java.util.List;

public record CreateRfqCommand(
        List<Long> requisitionLineIds,
        LocalDate startDate,
        LocalDate endDate,
        String category,
        String description) {
}
