package com.edupack.parameters.currency.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateCurrencyCommand extends CreateCurrencyCommand {

    @NotNull(message = "Currency ID should be provided")
    private Long id;

}
