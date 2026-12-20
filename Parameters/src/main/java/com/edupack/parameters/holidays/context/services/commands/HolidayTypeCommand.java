package com.edupack.parameters.holidays.context.services.commands;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HolidayTypeCommand {

    @NotBlank(message = "Holiday type name is required")
    private String name;

    private String description;
}
