package com.edupack.supplier.Services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Services.commands
 * @Date 16/8/2023
 */
@Data
public class CreateSupplierDocumentType {
    /* Created by knowhow on 16/8/2023 */
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Type should be provided")
    private String name;

    @NotBlank(message = "Attachment should be provided")
    private Boolean mandatory;
}
 