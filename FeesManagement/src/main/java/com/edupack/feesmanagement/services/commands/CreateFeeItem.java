package com.edupack.feesmanagement.services.commands;

import com.edupack.feesmanagement.Models.Enums.FeeCategory;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateFeeItem {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Fee code should be provided")
    private String feeCode;

    @NotBlank(message = "Fee name should be provided")
    private String name;

    private String description;

    private FeeCategory category = FeeCategory.OTHER;

    @JsonAlias({"isRefundable"})
    private Boolean refundable = false;

    private Long glAccountId;

    private Boolean active = true;
}
