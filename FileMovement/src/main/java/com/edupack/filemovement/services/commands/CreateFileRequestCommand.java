package com.edupack.filemovement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload for raising a borrow request for a physical file.
 */
public record CreateFileRequestCommand(
        @NotNull(message = "User id is required") Long userId,
        @NotBlank(message = "File name is required") String fileName,
        String fileType,
        String serialNo,
        @Size(max = 1000, message = "Description must not exceed 1000 characters") String description) {
}
