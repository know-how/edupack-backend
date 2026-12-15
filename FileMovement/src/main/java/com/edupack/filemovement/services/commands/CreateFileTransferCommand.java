package com.edupack.filemovement.services.commands;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Payload for initiating a hand-over of a physical file to another user.
 */
public record CreateFileTransferCommand(
        @NotNull(message = "File id is required") Long fileDetailId,
        @NotNull(message = "From user is required") Long fromUser,
        @NotNull(message = "To user is required") Long toUser,
        @NotNull(message = "Transfer date is required") LocalDate transferDate,
        @Size(max = 1000, message = "Notes must not exceed 1000 characters") String notes) {
}
