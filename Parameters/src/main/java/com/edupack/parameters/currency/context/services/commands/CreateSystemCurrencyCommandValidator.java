package com.edupack.parameters.currency.context.services.commands;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.validations.Validations;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import lombok.val;
import org.springframework.stereotype.Component;

@Component
public class CreateSystemCurrencyCommandValidator {

    private final SystemCurrencyRepository systemCurrencyRepository;

    public CreateSystemCurrencyCommandValidator(SystemCurrencyRepository systemCurrencyRepository) {
        this.systemCurrencyRepository = systemCurrencyRepository;
    }

    public void validate(CreateSystemCurrencyCommand createCurrencyCommand) {

        Validations.validate(createCurrencyCommand);

//        if (createCurrencyCommand.getRateToDefault() <= 0) {
//            throw new InvalidRequestException("Rate to the default cannot be negative of equal to 0");
//        }

        val nameExists = systemCurrencyRepository.existsByName(createCurrencyCommand.getName());

        if (nameExists) {
            throw new InvalidRequestException("A currency with the same name already exist");
        }

        val codeExists = systemCurrencyRepository.existsByCode(createCurrencyCommand.getCode());

        if (codeExists) {
            throw new InvalidRequestException("A currency with the same code already exist");
        }

        if (createCurrencyCommand.isDefaultCurrency()) {
            val defaultAlreadyExists = systemCurrencyRepository.existsByDefaultCurrencyIsTrue();

            if (defaultAlreadyExists) {
                throw new InvalidRequestException("A default currency Already exists");
            }
        }

    }
}
