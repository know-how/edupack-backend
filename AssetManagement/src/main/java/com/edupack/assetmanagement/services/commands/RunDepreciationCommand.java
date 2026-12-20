package com.edupack.assetmanagement.services.commands;

import java.time.LocalDate;

public record RunDepreciationCommand(LocalDate runDate, Long fiscalYearId) {
}
