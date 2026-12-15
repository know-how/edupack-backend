package com.edupack.fleetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Vehicle operating expense. Maps the {@code vehicle_expense} table.
 */
@Entity
@Table(name = "vehicle_expense")
@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleExpense extends BaseEntity {

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "last_closing_mileage")
    private Double lastClosingMileage;

    @Column(name = "expense_type", length = 50)
    private String expenseType;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "expense_cost", precision = 19, scale = 4)
    private BigDecimal expenseCost;

    @Column(name = "notes", length = 500)
    private String notes;
}
