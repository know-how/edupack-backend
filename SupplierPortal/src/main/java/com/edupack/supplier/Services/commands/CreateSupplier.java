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
public class CreateSupplier {
    /* Created by knowhow on 16/8/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Supplier name should be provided")
    private String name;

    @NotBlank(message = "Supplier phone number should be provided")
    private String phoneNumber;

    @NotBlank(message = "Supplier email should be provided")
    private String email;

    @NotBlank(message = "Supplier address should be provided")
    private String address;
}
 