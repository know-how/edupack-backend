package com.edupack.filemovement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Payload for appending captured content to a registered file.
 */
public record AddFileContentCommand(
        @NotBlank(message = "Content is required") String content,
        @PositiveOrZero(message = "Pages cannot be negative") Double pages) {
}
