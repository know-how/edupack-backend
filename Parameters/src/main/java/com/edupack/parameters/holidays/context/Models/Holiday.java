package com.edupack.parameters.holidays.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.holidays.context.services.commands.CreateHoliday;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "holidays")
@Getter
@Setter
@NoArgsConstructor
public class Holiday extends BaseEntity {

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne()
    private HolidayDefinition definition;

    @Column(name = "country_code", length = 2)
    private String countryCode = "ZW";

    @Column(length = 30)
    private String source = "GENERATED";

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_code", referencedColumnName = "code", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Country country;

    @JsonProperty("country")
    public Map<String, Object> countrySummary() {
        if (country == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", country.getId());
        map.put("name", country.getName());
        map.put("code", country.getCode());
        map.put("label", country.getName() + " (" + country.getCode() + ")");
        return map;
    }

    public static Holiday fromCommand(CreateHoliday createHoliday) {
        if (createHoliday == null) return null;
        Holiday holiday = new Holiday();
        holiday.update(createHoliday);
        return holiday;
    }

    public void update(CreateHoliday createHoliday) {
        this.setDate(createHoliday.getDate());
        if (createHoliday.getCountryCode() != null) this.setCountryCode(createHoliday.getCountryCode());
        if (createHoliday.getSource() != null) this.setSource(createHoliday.getSource());
    }

    @Transient
    public String getName() {
        return definition != null ? definition.getName() : "Unnamed Holiday";
    }
}
