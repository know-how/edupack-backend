package com.edupack.fleetmanagement.services.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Aggregated vehicle expense figures used by the expense summary endpoint.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleExpenseSummary {

    private BigDecimal totalCost;
    private long count;
}
