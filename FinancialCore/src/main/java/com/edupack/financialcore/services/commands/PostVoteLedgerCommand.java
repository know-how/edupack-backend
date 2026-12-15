package com.edupack.financialcore.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PostVoteLedgerCommand(
        BigDecimal debit,
        BigDecimal credit,
        String source,
        String externalDoc,
        String status,
        String description,
        LocalDate transactionDate) {
}
