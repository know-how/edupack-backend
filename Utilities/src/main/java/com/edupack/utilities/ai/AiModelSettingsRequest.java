package com.edupack.utilities.ai;

import jakarta.validation.constraints.Size;

/** Model lifecycle settings: state, visibility, default and role restriction. */
public record AiModelSettingsRequest(
        @Size(max = 20) String state,
        Boolean visibleToUsers,
        Boolean isDefault,
        @Size(max = 1000) String allowedRoles
) {}
