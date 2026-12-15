package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.Size;

public record VirementDecisionCommand(
        @Size(max = 120, message = "Authorised by must not exceed 120 characters")
        String authorisedBy) {
}
