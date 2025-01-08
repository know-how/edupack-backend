package com.edupack.procurement.comparative.service.commads;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.procurement.comparative.service.commads
 * @Date 24/10/2023
 */
@Data
public class CreateComparativeWeight {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Weight name should be privided")
    private String name;

    @NotBlank(message = "Weight should be provided")
    private Double weight;
}
