package com.edupack.parameters.holidays.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.holidays.context.services.commands.CreateHoliday;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Entity
@Table(name = "holidays", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"date"}) // A date can only be a holiday once
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Holiday extends BaseEntity {

    @Column(nullable = false)
    private LocalDate date;

    /**
     * A reference back to the definition of this holiday.
     * Many holiday instances (e.g., Christmas 2023, 2024) can point to one definition.
     */
//    @JsonIgnore
    @ManyToOne()
//    @JoinColumn(name = "definition_id", nullable = false)
    private HolidayDefinition definition;

    public static Holiday fromCommand(CreateHoliday createHoliday) {
        if (createHoliday == null) {
            return null;
        }
        Holiday holiday = new Holiday();
        holiday.update(createHoliday);
        return holiday;
    }

    public void update(CreateHoliday createHoliday) {
        this.setDate(createHoliday.getDate());
    }

    // You can delegate getting the name to the definition
    @Transient // This means it's not a database column
    public String getName() {
        return definition != null ? definition.getName() : "Unnamed Holiday";
    }
}