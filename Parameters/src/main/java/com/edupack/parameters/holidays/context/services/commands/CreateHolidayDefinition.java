package com.edupack.parameters.holidays.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.holidays.context.services.commands
 * @DATE : 09/18/2025-12:16
 */
@Data
public class CreateHolidayDefinition {
    @JsonIgnore
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}$", message = "Country code must be a 2-letter uppercase ISO code")
    @Column(nullable = false, length = 2)
    private String countryCode;

    /**
     * A flag to indicate if this holiday should be automatically generated each year.
     * Set to false for one-off holidays.
     */
    @Column(nullable = false)
    private boolean isRecurring = false;

    /**
     * The day of the month for the recurring holiday (e.g., 25 for Christmas).
     */
    @Min(1)
    @Max(31)
    @Column(nullable = true)
    private Integer recurrenceDayOfMonth;

    /**
     * The month of the year for the recurring holiday (1=Jan, 12=Dec).
     */
    @Min(1)
    @Max(12)
    @Column(nullable = true)
    private Integer recurrenceMonth;
}
