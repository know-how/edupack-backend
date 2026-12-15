package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateVirementCommand(
        BigDecimal amount,
        @Size(max = 64, message = "Debit vote code must not exceed 64 characters")
        String debitVoteCode,
        @Size(max = 64, message = "Credit vote code must not exceed 64 characters")
        String creditVoteCode,
        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description,
        @Size(max = 120, message = "Authorised by must not exceed 120 characters")
        String authorisedBy) {
}
