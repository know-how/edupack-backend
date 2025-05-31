package com.edupack.feesmanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.commands
 * @DATE : 04/28/2025
 */
@Data
public class CreateFeeType {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Fee type name is required")
    private String name;

    private String description;
}
