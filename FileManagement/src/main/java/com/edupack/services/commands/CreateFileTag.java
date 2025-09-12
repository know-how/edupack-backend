package com.edupack.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.services.commands
 * @DATE : 08/24/2025
 */
@Data
public class CreateFileTag {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Name should be provided")
    private String name; // e.g., "Confidential", "Academic Year 2024", "Research"
}
