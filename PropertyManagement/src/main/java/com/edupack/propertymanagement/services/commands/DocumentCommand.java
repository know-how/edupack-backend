package com.edupack.propertymanagement.services.commands;

public record DocumentCommand(
        String name,
        String description,
        String path) {
}
