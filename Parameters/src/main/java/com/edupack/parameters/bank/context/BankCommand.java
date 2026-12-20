package com.edupack.parameters.bank.context;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class BankCommand {
    @JsonIgnore
    private long id;

    @NotBlank(message = "Bank name should be provided")
    private String name;

    private String code;
    private String countryCode;
    private Long currencyId;
    private String swiftCode;
    private String headOfficeAddress;
    private String contactDetails;
    private String branch;
    private String accountNumber;
}
