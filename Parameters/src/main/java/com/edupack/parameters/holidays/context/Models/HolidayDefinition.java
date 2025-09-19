package com.edupack.parameters.holidays.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.holidays.context.services.commands.CreateHolidayDefinition;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.holidays.context.Models
 * @DATE : 09/18/2025-11:12
 */
@Entity
@Table(name = "holiday_definitions")
@Getter
@Setter
@NoArgsConstructor
public class HolidayDefinition extends BaseEntity {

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

    public static HolidayDefinition fromCommand(CreateHolidayDefinition createHolidayDefinition){
        if(createHolidayDefinition == null){
            return null;
        }

        HolidayDefinition holidayDefinition = new HolidayDefinition();

        holidayDefinition.update(createHolidayDefinition);
        return holidayDefinition;
    }

    public void update(CreateHolidayDefinition createHolidayDefinition){
        this.setName(createHolidayDefinition.getName());
        this.setCountryCode(createHolidayDefinition.getCountryCode());
        this.setRecurring(createHolidayDefinition.isRecurring());
        this.setRecurrenceDayOfMonth(createHolidayDefinition.getRecurrenceDayOfMonth());
        this.setRecurrenceMonth(createHolidayDefinition.getRecurrenceMonth());
    }
}
