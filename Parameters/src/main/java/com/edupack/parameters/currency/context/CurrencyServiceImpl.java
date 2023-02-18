package com.edupack.parameters.currency.context;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Optional;

@Slf4j
@Service
public class CurrencyServiceImpl extends DomainServiceImpl<Currency, CreateCurrencyCommand, UpdateCurrencyCommand>  implements CurrencyService{

    private final CurrencyDao currencyDao;

    private final CreateCurrencyCommandValidator createCurrencyCommandValidator;

    private final UpdateCurrencyCommandValidator updateCurrencyCommandValidator;

    public CurrencyServiceImpl(CurrencyDao currencyDao,
                           CreateCurrencyCommandValidator createCurrencyCommandValidator,
                           UpdateCurrencyCommandValidator updateCurrencyCommandValidator) {
        super(currencyDao);
        this.currencyDao = currencyDao;
        this.createCurrencyCommandValidator = createCurrencyCommandValidator;
        this.updateCurrencyCommandValidator = updateCurrencyCommandValidator;
    }

    @Override
    public Currency create(CreateCurrencyCommand createCurrencyCommand) {

        createCurrencyCommandValidator.validate(createCurrencyCommand);

        val currency = Currency.fromCommand(createCurrencyCommand);

        return currencyDao.save(currency);
    }

    @Override
    public Currency update(UpdateCurrencyCommand updateDto) {

        updateCurrencyCommandValidator.validate(updateDto);

        val currency = findById(updateDto.getId());

        currency.update(updateDto);

        return currencyDao.save(currency);
    }

    @Override
    public Currency findByCode(String currencyCode) {

        return currencyDao.findByCode(currencyCode)
                .orElseThrow(() -> new RecordNotFoundException("Currency with code [" + currencyCode + "] was not found"));

    }

    @Override
    protected Class<Currency> getEntityClass() {
        return Currency.class;
    }

    @Override
    public CurrencyConversion convert(double amount, String fromCurrencyCode, String toCurrencyCode) {

        val fromCurrency = findByCode(fromCurrencyCode);

        val toCurrency = findByCode(toCurrencyCode);

        val conversionResultAmount = BigDecimal.valueOf(amount)
                .multiply(BigDecimal.valueOf(toCurrency.getRateToDefault()))
                .divide(BigDecimal.valueOf(fromCurrency.getRateToDefault()), new MathContext(4, RoundingMode.CEILING));

        return CurrencyConversion.builder()
                .conversionResultAmount(conversionResultAmount.doubleValue())
                .fromAmount(amount)
                .fromCurrencyCode(fromCurrencyCode)
                .toCurrencyCode(toCurrencyCode)
                .build();

    }

    @Override
    public CurrencyConversion convert(double amount, Currency fromCurrency, Currency toCurrency) {

        val conversionResultAmount = BigDecimal.valueOf(amount)
                .multiply(BigDecimal.valueOf(toCurrency.getRateToDefault()))
                .divide(BigDecimal.valueOf(fromCurrency.getRateToDefault()), new MathContext(4, RoundingMode.CEILING));

        return CurrencyConversion.builder()
                .conversionResultAmount(conversionResultAmount.doubleValue())
                .fromAmount(amount)
                .fromCurrencyCode(fromCurrency.getCode())
                .toCurrencyCode(toCurrency.getCode())
                .build();

    }

    @Override
    public Optional<Currency> findDefault(){
        return currencyDao.findByDefaultCurrencyTrue();
    }

    @Override
    public Page<Currency> findAllActive(Pageable pageable) {
        return currencyDao.findByActiveIsTrue(pageable);
    }

    @Override
    public Collection<Currency> findAllActive() {
        return currencyDao.findByActiveIsTrue();
    }
}
