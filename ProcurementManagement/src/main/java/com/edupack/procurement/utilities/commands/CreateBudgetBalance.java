package com.edupack.procurement.utilities.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.commands
 * @Date 17/11/2022
 */
@Getter
@Setter
@Data
public class CreateBudgetBalance {
    /* Created by knowhow on 17/11/2022 */

    @JsonIgnore
    private long id;

    private BigDecimal balance;
    private long department;
}
 