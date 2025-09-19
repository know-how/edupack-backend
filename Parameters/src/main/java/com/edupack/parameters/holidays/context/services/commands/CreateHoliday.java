package com.edupack.parameters.holidays.context.services.commands;

import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.holidays.context.services.commands
 * @DATE : 09/18/2025-11:50
 */

@Data
public class CreateHoliday {
    @JsonIgnore
    private Long id;

    private LocalDate date;
    private Long definition;
}
