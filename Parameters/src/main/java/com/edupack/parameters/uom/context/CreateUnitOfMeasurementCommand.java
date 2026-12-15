package com.edupack.parameters.uom.context;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateUnitOfMeasurementCommand {

    @NotBlank(message = "Unit name is required")
    @Size(max = 120, message = "Unit name must not exceed 120 characters")
    private String name;

    @NotBlank(message = "Unit code is required")
    @Size(max = 32, message = "Unit code must not exceed 32 characters")
    private String code;

    @Size(max = 16, message = "Unit symbol must not exceed 16 characters")
    private String symbol;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}
