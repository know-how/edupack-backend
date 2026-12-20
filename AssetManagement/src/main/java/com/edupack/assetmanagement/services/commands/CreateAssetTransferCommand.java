package com.edupack.assetmanagement.services.commands;

import java.time.LocalDate;

public record CreateAssetTransferCommand(
        Long toCampusId,
        Long toLocationId,
        Long toCostCenterId,
        Long toDepartmentId,
        String toFundSource,
        String reason,
        LocalDate requestedDate,
        String requestedBy,
        LocalDate effectiveDate,
        String fundingClearanceReference,
        String approvalReference,
        String approvalDocumentPath) {
}
