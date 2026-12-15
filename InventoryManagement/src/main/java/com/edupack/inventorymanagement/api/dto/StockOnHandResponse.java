package com.edupack.inventorymanagement.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload describing the quantity of a product currently available in
 * a warehouse.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockOnHandResponse {

    private Long productId;
    private Long warehouseId;
    private Integer quantityOnHand;
}
