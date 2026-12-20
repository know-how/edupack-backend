package com.edupack.parameters.holidays.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.country.context.Country;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "holiday_generation_history")
public class HolidayGenerationHistory extends BaseEntity {

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;
    @Column(name = "holiday_year", nullable = false)
    private Integer holidayYear;
    @Column(name = "definitions_count")
    private Integer definitionsCount = 0;
    @Column(name = "generated_count")
    private Integer generatedCount = 0;
    @Column(name = "skipped_count")
    private Integer skippedCount = 0;
    @Column(name = "run_type", length = 30)
    private String runType = "MANUAL";
    @Column(name = "run_by", length = 255)
    private String runBy;
    @Column(name = "generated_at")
    private LocalDateTime generatedAt = LocalDateTime.now();
    @Column(length = 500)
    private String notes;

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
}
