package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateVehicleExpenseCommand {

    private Long id;

    @NotNull
    private LocalDate expenseDate;

    @NotNull
    private Long vehicleId;

    private Double lastClosingMileage;

    @NotBlank
    @Size(max = 50)
    private String expenseType;

    @Size(max = 500)
    private String description;

    @NotNull
    @DecimalMin("0.0")
    @Digits(integer = 15, fraction = 4)
    private BigDecimal expenseCost;

    @Size(max = 500)
    private String notes;

    /** When true and the vehicle is asset-linked, the cost is capitalised to the asset. */
    private Boolean capitalize;

    private Long budgetId;

    @Size(max = 20)
    private String creditAccountNumber;

    private Long fiscalYearId;
}
