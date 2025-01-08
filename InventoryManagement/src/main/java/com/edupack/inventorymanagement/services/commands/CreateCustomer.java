package com.edupack.inventorymanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.commands
 * @Date 09/10/2023
 */
@Data
public class CreateCustomer {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Customer code should be provided")
    private String customerCode;

    @NotBlank(message = "Customer name should be provided")
    private String customerName;

    @NotBlank(message = "Contact person should be provided")
    private String contactPerson;

    @NotBlank(message = "Contact number should be provided")
    private String contactNumber;

    @NotBlank(message = "Email address should be provided")
    private String emailAddress;

    @NotBlank(message = "Billing address should be provided")
    private String billingAddress;

    @NotBlank(message = "Shipping address should be provided")
    private String shippingAddress;
}
