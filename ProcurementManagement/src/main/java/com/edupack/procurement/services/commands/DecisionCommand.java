package com.edupack.procurement.services.commands;

public record DecisionCommand(
        String approver,
        String comments) {
}
