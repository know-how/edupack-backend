package com.edupack.procurement.utilities.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.commands
 * @Date 17/11/2022
 */
@Data
public class CreateAllocationLedger {
    /* Created by knowhow on 17/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Sub department should be provided")
    private long department;

    @NotBlank(message = "Allocator should be provided")
    private long allocator;

    @NotBlank(message = "Currency should be provided")
    private long currency;

    @NotBlank(message = "allocated amount should be provided")
    private BigDecimal credit;

    private BigDecimal debit;
}
 