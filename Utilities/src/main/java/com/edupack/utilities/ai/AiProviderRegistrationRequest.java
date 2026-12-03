package com.edupack.utilities.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AiProviderRegistrationRequest(
        @NotBlank
        @Size(max = 64)
        @Pattern(regexp = "[a-zA-Z0-9][a-zA-Z0-9_-]*")
        String id,
        @NotBlank @Size(max = 120) String name,
        @Size(max = 120) String vendor,
        @NotBlank @Size(max = 500) String baseUrl,
        @Size(max = 500) String description
) {}
