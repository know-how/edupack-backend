package com.edupack.Recruitment.context.services.commands;

import java.math.BigDecimal;

public record SaveSelectionSchemeCommand(
        String name,
        String description,
        Integer academicWeight,
        Integer experienceWeight,
        Integer interviewWeight,
        Integer minimumScore,
        String status) {
}
