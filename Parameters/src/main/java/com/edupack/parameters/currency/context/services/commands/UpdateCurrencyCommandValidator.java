package com.edupack.parameters.currency.context.services.commands;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.validations.Validations;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import lombok.val;
import org.springframework.stereotype.Component;

@Component
public class UpdateCurrencyCommandValidator {

    private final SystemCurrencyRepository systemCurrencyRepository;

    public UpdateCurrencyCommandValidator(SystemCurrencyRepository systemCurrencyRepository) {
        this.systemCurrencyRepository = systemCurrencyRepository;
    }

    public void validate(UpdateCurrencyCommand updateCurrencyCommand) {

        Validations.validate(updateCurrencyCommand);

//        if (updateCurrencyCommand.getRateToDefault() <= 0) {
//            throw new InvalidRequestException("Rate to the default cannot be negative of equal to 0");
//        }

        val id = updateCurrencyCommand.getId();

        val name = updateCurrencyCommand.getName();

        val code = updateCurrencyCommand.getCode();

        val nameOccupied = systemCurrencyRepository.existsByNameAndIdIsNot(name, id);

        if (nameOccupied) {
            throw new InvalidRequestException("There is another currency with the same name");
        }

        val codeOccupied = systemCurrencyRepository.existsByCodeAndIdIsNot(code, id);

        if (codeOccupied) {
            throw new InvalidRequestException("There is another currency with the same code");
        }

        val defaultAlreadyExists = systemCurrencyRepository.existsByDefaultCurrencyIsTrueAndIdIsNot(id);

        if (defaultAlreadyExists && updateCurrencyCommand.isDefaultCurrency()) {
            throw new InvalidRequestException("A default currency Already exists");
        }

    }
}
