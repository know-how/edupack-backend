package com.edupack.parameters.bank.context;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Data
public class BankCommand {

    @JsonIgnore
    private long id;

    @NotBlank(message = "Bank name should be provided")
    private String name;

    private String code;

}
