package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddVoucherAttachmentCommand(
        @Size(max = 64, message = "Attachment type must not exceed 64 characters")
        String attachmentType,
        @NotBlank(message = "Attachment path is required")
        @Size(max = 1000, message = "Attachment path must not exceed 1000 characters")
        String path,
        @Size(max = 500, message = "Notes must not exceed 500 characters")
        String notes) {
}
