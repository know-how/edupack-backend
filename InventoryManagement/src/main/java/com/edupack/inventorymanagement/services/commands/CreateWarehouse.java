package com.edupack.inventorymanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.commands
 * @Date 06/10/2023
 */
@Data
public class CreateWarehouse {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Warehouse name should be provided")
    private String name;

    @NotBlank(message = "Warehouse code should be provided")
    private String code;

    @NotBlank(message = "Warehouse location should be provided")
    private String location;
}
