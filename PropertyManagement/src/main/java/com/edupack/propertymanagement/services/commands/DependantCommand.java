package com.edupack.propertymanagement.services.commands;

public record DependantCommand(
        String fullName,
        String gender,
        String nationalId,
        String relationship) {
}
