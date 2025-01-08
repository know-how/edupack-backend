package com.edupack.parameters.edupackaccount.context;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class CreateSchoolAccountCommand {

    @NotBlank(message = "Bank name should be provided")
    private String bank;

    @NotBlank(message = "Account number should be provided")
    private String accountNumber;

    @NotBlank(message = "Account name should be provided")
    private String accountName;

}
