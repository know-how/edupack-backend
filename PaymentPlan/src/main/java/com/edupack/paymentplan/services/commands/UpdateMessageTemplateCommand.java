package com.edupack.paymentplan.services.commands;

import jakarta.validation.constraints.Size;

public record UpdateMessageTemplateCommand(
        @Size(max = 2000, message = "Template must not exceed 2000 characters")
        String template) {
}
