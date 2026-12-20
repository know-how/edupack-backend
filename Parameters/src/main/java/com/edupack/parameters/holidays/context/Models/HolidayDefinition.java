package com.edupack.parameters.holidays.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.holidays.context.services.commands.CreateHolidayDefinition;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "holiday_definitions")
@Getter
@Setter
@NoArgsConstructor
public class HolidayDefinition extends BaseEntity {

    @NotBlank
    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "country_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "deleted", "active", "tenantId",
            "version", "createdBy", "lastModifiedBy", "createdDate", "lastModifiedDate"})
    private Country country;

    @Column(nullable = false)
    private boolean isRecurring = false;

    @Min(1)
    @Max(31)
    private Integer recurrenceDayOfMonth;

    @Min(1)
    @Max(12)
    private Integer recurrenceMonth;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "holiday_type_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "deleted", "active", "tenantId",
            "version", "createdBy", "lastModifiedBy", "createdDate", "lastModifiedDate"})
    private HolidayType holidayType;

    private Boolean paid = true;

    @Column(name = "applies_to", length = 100)
    private String appliesTo = "ALL";

    @Transient
    public String getCountryCode() {
        return country == null ? null : country.getCode();
    }

    @Transient
    public String getHolidayTypeName() {
        return holidayType == null ? null : holidayType.getName();
    }

    public static HolidayDefinition fromCommand(CreateHolidayDefinition createHolidayDefinition) {
        if (createHolidayDefinition == null) return null;
        HolidayDefinition holidayDefinition = new HolidayDefinition();
        holidayDefinition.update(createHolidayDefinition);
        return holidayDefinition;
    }

    public void update(CreateHolidayDefinition command) {
        this.setName(command.getName());
        this.setRecurring(command.isRecurring());
        this.setRecurrenceDayOfMonth(command.getRecurrenceDayOfMonth());
        this.setRecurrenceMonth(command.getRecurrenceMonth());
        if (command.getPaid() != null) this.setPaid(command.getPaid());
        if (command.getAppliesTo() != null) this.setAppliesTo(command.getAppliesTo());
    }
}
