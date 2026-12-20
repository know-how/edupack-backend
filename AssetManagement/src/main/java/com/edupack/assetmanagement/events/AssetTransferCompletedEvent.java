package com.edupack.assetmanagement.events;

/**
 * Published after a cross-campus / inter-department transfer has been approved
 * and executed so other registers (e.g. Fleet vehicles) can mirror the new
 * physical ownership dimensions.
 */
public record AssetTransferCompletedEvent(
        Long assetId,
        Long toCampusId,
        Long toLocationId,
        Long toCostCenterId,
        Long toDepartmentId,
        String toFundSource) {
}
