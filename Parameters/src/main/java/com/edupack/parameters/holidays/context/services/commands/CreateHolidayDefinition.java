package com.edupack.parameters.holidays.context.services.commands;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class CreateHolidayDefinition {
    private Long id;
    private String name;
    /** Accepts either the country database id or its ISO code. */
    private Long countryId;
    private String countryCode;
    @JsonAlias({"isRecurring"})
    private boolean isRecurring = false;
    private Integer recurrenceDayOfMonth;
    private Integer recurrenceMonth;
    /** Accepts either a managed holiday type id or its name. */
    private Long holidayTypeId;
    @JsonAlias({"type", "holidayTypeName"})
    private String holidayType = "Public Holiday";
    @JsonAlias({"isPaid"})
    private Boolean paid = true;
    private String appliesTo = "ALL";
}
