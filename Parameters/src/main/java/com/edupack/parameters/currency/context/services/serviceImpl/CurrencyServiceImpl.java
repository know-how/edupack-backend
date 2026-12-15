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
import com.edupack.parameters.currency.context.exchange.CurrencyExchangeRateService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Locale;
import java.util.Optional;

@Slf4j
@Service
public class CurrencyServiceImpl extends DomainServiceImpl<SystemCurrency, CreateSystemCurrencyCommand, UpdateCurrencyCommand>  implements CurrencyService {

    private final SystemCurrencyRepository systemCurrencyRepository;

    private final CreateSystemCurrencyCommandValidator createSystemCurrencyCommandValidator;

    private final UpdateCurrencyCommandValidator updateCurrencyCommandValidator;
    private final CurrencyExchangeRateService exchangeRateService;

    public CurrencyServiceImpl(SystemCurrencyRepository systemCurrencyRepository,
                               CreateSystemCurrencyCommandValidator createSystemCurrencyCommandValidator,
                               UpdateCurrencyCommandValidator updateCurrencyCommandValidator,
                               CurrencyExchangeRateService exchangeRateService) {
        super(systemCurrencyRepository);
        this.systemCurrencyRepository = systemCurrencyRepository;
        this.createSystemCurrencyCommandValidator = createSystemCurrencyCommandValidator;
        this.updateCurrencyCommandValidator = updateCurrencyCommandValidator;
        this.exchangeRateService = exchangeRateService;
    }

    @Override
    public SystemCurrency create(CreateSystemCurrencyCommand createCurrencyCommand) {
        createSystemCurrencyCommandValidator.validate(createCurrencyCommand);

        normalize(createCurrencyCommand);
        if (createCurrencyCommand.isDefaultCurrency()) {
            createCurrencyCommand.setExchangeRate(BigDecimal.ONE);
            if (createCurrencyCommand.getEffectiveDate() == null) {
                createCurrencyCommand.setEffectiveDate(LocalDate.now());
            }
        }

        val currency = SystemCurrency.fromCommand(createCurrencyCommand);
        SystemCurrency saved = systemCurrencyRepository.save(currency);
        exchangeRateService.recordInitialRate(saved, saved.getExchangeRate(), saved.getEffectiveDate());
        return saved;
    }

    @Override
    public SystemCurrency update(UpdateCurrencyCommand updateDto) {
        updateCurrencyCommandValidator.validate(updateDto);

        val currency = findById(updateDto.getId());
        BigDecimal previousRate = currency.getExchangeRate();
        LocalDate previousDate = currency.getEffectiveDate();

        normalize(updateDto);
        if (updateDto.isDefaultCurrency()) {
            updateDto.setExchangeRate(BigDecimal.ONE);
            if (updateDto.getEffectiveDate() == null) {
                updateDto.setEffectiveDate(LocalDate.now());
            }
        }

        currency.update(updateDto);
        SystemCurrency saved = systemCurrencyRepository.save(currency);

        boolean rateChanged = !sameRate(previousRate, saved.getExchangeRate());
        boolean dateChanged = !sameDate(previousDate, saved.getEffectiveDate());
        if (!saved.isDefaultCurrency() && (rateChanged || dateChanged)) {
            exchangeRateService.recordInitialRate(saved, saved.getExchangeRate(), saved.getEffectiveDate());
        }
        return saved;
    }

    private void normalize(CreateSystemCurrencyCommand command) {
        if (command == null) {
            return;
        }
        if (command.getCode() != null) {
            command.setCode(command.getCode().trim().toUpperCase(Locale.ROOT));
        }
        if (command.getSymbolPosition() == null || command.getSymbolPosition().isBlank()) {
            command.setSymbolPosition("BEFORE");
        }
        if (command.getDecimalPrecision() == null) {
            command.setDecimalPrecision(2);
        }
        if (command.getExchangeRate() == null || command.getExchangeRate().signum() <= 0) {
            command.setExchangeRate(BigDecimal.ONE);
        }
    }

    private boolean sameRate(BigDecimal left, BigDecimal right) {
        if (left == null || right == null) {
            return left == right;
        }
        return left.compareTo(right) == 0;
    }

    private boolean sameDate(LocalDate left, LocalDate right) {
        return left == null ? right == null : left.equals(right);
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
