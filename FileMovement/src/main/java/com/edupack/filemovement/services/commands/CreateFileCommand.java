package com.edupack.filemovement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload for registering a new physical file or updating an existing one.
 */
public record CreateFileCommand(
        @NotBlank(message = "File name is required") String fileName,
        String fileType,
        @NotBlank(message = "Serial number is required") String serialNo,
        @Size(max = 1000, message = "Description must not exceed 1000 characters") String description) {
}
