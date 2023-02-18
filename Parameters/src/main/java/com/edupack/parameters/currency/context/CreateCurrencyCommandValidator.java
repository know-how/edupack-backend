package com.edupack.parameters.currency.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.validations.Validations;
import lombok.val;
import org.springframework.stereotype.Component;

@Component
public class CreateCurrencyCommandValidator {

    private final CurrencyDao currencyDao;

    public CreateCurrencyCommandValidator(CurrencyDao currencyDao) {
        this.currencyDao = currencyDao;
    }

    public void validate(CreateCurrencyCommand createCurrencyCommand) {

        Validations.validate(createCurrencyCommand);

        if (createCurrencyCommand.getRateToDefault() <= 0) {
            throw new InvalidRequestException("Rate to the default cannot be negative of equal to 0");
        }

        val nameExists = currencyDao.existsByName(createCurrencyCommand.getName());

        if (nameExists) {
            throw new InvalidRequestException("A currency with the same name already exist");
        }

        val codeExists = currencyDao.existsByCode(createCurrencyCommand.getCode());

        if (codeExists) {
            throw new InvalidRequestException("A currency with the same code already exist");
        }

        if (createCurrencyCommand.isDefaultCurrency()) {
            val defaultAlreadyExists = currencyDao.existsByDefaultCurrencyIsTrue();

            if (defaultAlreadyExists) {
                throw new InvalidRequestException("A default currency Already exists");
            }
        }

    }
}
