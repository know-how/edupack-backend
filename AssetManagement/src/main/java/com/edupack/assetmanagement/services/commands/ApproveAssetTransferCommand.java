package com.edupack.assetmanagement.services.commands;

import java.time.LocalDate;

public record ApproveAssetTransferCommand(
        String approvedBy,
        LocalDate approvalDate,
        String approvalReference,
        String approvalDocumentPath,
        LocalDate effectiveDate,
        String fundingClearanceReference) {
}
