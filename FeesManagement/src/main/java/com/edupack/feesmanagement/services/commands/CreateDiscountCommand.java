package com.edupack.feesmanagement.services.commands;

import com.edupack.feesmanagement.Models.Enums.DiscountType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class CreateDiscountCommand {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Discount code is required")
    private String code;

    private String name;
    private String description;
    private DiscountType discountType = DiscountType.PERCENTAGE;
    private BigDecimal value = BigDecimal.ZERO;
    private LocalDate validFrom;
    private LocalDate validTo;
    private Boolean requiresApproval = false;
    private Boolean active = true;
    private List<Long> feeItemIds = new ArrayList<>();
}
