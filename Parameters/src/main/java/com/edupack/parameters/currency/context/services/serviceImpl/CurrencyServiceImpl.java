package com.edupack.parameters.currency.context.services.serviceImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import com.edupack.parameters.currency.context.services.CurrencyService;
import com.edupack.parameters.currency.context.services.commands.CreateSystemCurrencyCommand;
import com.edupack.parameters.currency.context.services.commands.CreateSystemCurrencyCommandValidator;
import com.edupack.parameters.currency.context.services.commands.UpdateCurrencyCommand;
import com.edupack.parameters.currency.context.services.commands.UpdateCurrencyCommandValidator;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;

@Slf4j
@Service
public class CurrencyServiceImpl extends DomainServiceImpl<SystemCurrency, CreateSystemCurrencyCommand, UpdateCurrencyCommand>  implements CurrencyService {

    private final SystemCurrencyRepository systemCurrencyRepository;

    private final CreateSystemCurrencyCommandValidator createSystemCurrencyCommandValidator;

    private final UpdateCurrencyCommandValidator updateCurrencyCommandValidator;

    public CurrencyServiceImpl(SystemCurrencyRepository systemCurrencyRepository,
                               CreateSystemCurrencyCommandValidator createSystemCurrencyCommandValidator,
                               UpdateCurrencyCommandValidator updateCurrencyCommandValidator) {
        super(systemCurrencyRepository);
        this.systemCurrencyRepository = systemCurrencyRepository;
        this.createSystemCurrencyCommandValidator = createSystemCurrencyCommandValidator;
        this.updateCurrencyCommandValidator = updateCurrencyCommandValidator;
    }

    @Override
    public SystemCurrency create(CreateSystemCurrencyCommand createCurrencyCommand) {

//        createCurrencyCommandValidator.validate(createCurrencyCommand);


        val currency = SystemCurrency.fromCommand(createCurrencyCommand);

        return systemCurrencyRepository.save(currency);
    }

    @Override
    public SystemCurrency update(UpdateCurrencyCommand updateDto) {

        updateCurrencyCommandValidator.validate(updateDto);

        val currency = findById(updateDto.getId());

        currency.update(updateDto);

        return systemCurrencyRepository.save(currency);
    }

    @Override
    public SystemCurrency findByCode(String currencyCode) {

        return systemCurrencyRepository.findByCode(currencyCode)
                .orElseThrow(() -> new RecordNotFoundException("Currency with code [" + currencyCode + "] was not found"));

    }

    @Override
    protected Class<SystemCurrency> getEntityClass() {
        return SystemCurrency.class;
    }

//    @Override
//    public CurrencyConversion convert(double amount, String fromCurrencyCode, String toCurrencyCode) {
//
//        val fromCurrency = findByCode(fromCurrencyCode);
//
//        val toCurrency = findByCode(toCurrencyCode);
//
//        val conversionResultAmount = BigDecimal.valueOf(amount)
//                .multiply(BigDecimal.valueOf(toCurrency.getRateToDefault()))
//                .divide(BigDecimal.valueOf(fromCurrency.getRateToDefault()), new MathContext(4, RoundingMode.CEILING));
//
//        return CurrencyConversion.builder()
//                .conversionResultAmount(conversionResultAmount.doubleValue())
//                .fromAmount(amount)
//                .fromCurrencyCode(fromCurrencyCode)
//                .toCurrencyCode(toCurrencyCode)
//                .build();
//
//    }

//    @Override
//    public CurrencyConversion convert(double amount, Currency fromCurrency, Currency toCurrency) {
//
//        val conversionResultAmount = BigDecimal.valueOf(amount)
//                .multiply(BigDecimal.valueOf(toCurrency.getRateToDefault()))
//                .divide(BigDecimal.valueOf(fromCurrency.getRateToDefault()), new MathContext(4, RoundingMode.CEILING));
//
//        return CurrencyConversion.builder()
//                .conversionResultAmount(conversionResultAmount.doubleValue())
//                .fromAmount(amount)
//                .fromCurrencyCode(fromCurrency.getCode())
//                .toCurrencyCode(toCurrency.getCode())
//                .build();
//
//    }

    @Override
    public Optional<SystemCurrency> findDefault(){
        return systemCurrencyRepository.findByDefaultCurrencyTrue();
    }

    @Override
    public Page<SystemCurrency> findAllActive(Pageable pageable) {
        return systemCurrencyRepository.findByActiveIsTrue(pageable);
    }

    @Override
    public Collection<SystemCurrency> findAllActive() {
        return systemCurrencyRepository.findByActiveIsTrue();
    }
}
