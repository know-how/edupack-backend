package com.edupack.parameters.uom.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Locale;

@Getter
@Setter
@Entity
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
@Table(name = "unit_of_measurement", uniqueConstraints = @UniqueConstraint(columnNames = "code"))
public class UnitOfMeasurement extends BaseEntity {

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 16)
    private String symbol;

    @Column(length = 500)
    private String description;

    public static UnitOfMeasurement fromCommand(CreateUnitOfMeasurementCommand command) {
        if (command == null) {
            return null;
        }
        UnitOfMeasurement unit = new UnitOfMeasurement();
        unit.apply(command);
        return unit;
    }

    public void update(CreateUnitOfMeasurementCommand command) {
        this.apply(command);
    }

    private void apply(CreateUnitOfMeasurementCommand command) {
        this.name = command.getName() == null ? null : command.getName().trim();
        this.code = command.getCode() == null ? null : command.getCode().trim().toUpperCase(Locale.ROOT);
        this.symbol = trimToNull(command.getSymbol());
        this.description = trimToNull(command.getDescription());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
