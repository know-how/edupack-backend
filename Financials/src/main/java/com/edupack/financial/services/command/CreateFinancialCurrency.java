package com.edupack.financial.services.command;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.financial.services.command
 * @DATE : 08/28/2025
 */
@Data
public class CreateFinancialCurrency {
    @JsonIgnore
    private Long id;

    @NotBlank(message ="Currency title should be provided")
    private String title;

    @NotBlank(message ="Currency code should be provided")
    private String code;

    @NotBlank(message ="Currency rate to USD should be provided")
    private Double rate; //converted to USD

    private Boolean isDefault;
}
