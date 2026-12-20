package com.edupack.parameters.holidays.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateHoliday {
    @JsonIgnore
    private Long id;
    private LocalDate date;
    private Long definition;
    private String countryCode;
    private String source = "MANUAL";
}
