package com.edupack.parameters.currency.context.exchange;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Service
public class CurrencyExchangeRateService {

    private final CurrencyExchangeRateRepository rateRepository;
    private final SystemCurrencyRepository currencyRepository;

    public CurrencyExchangeRateService(CurrencyExchangeRateRepository rateRepository,
                                       SystemCurrencyRepository currencyRepository) {
        this.rateRepository = rateRepository;
        this.currencyRepository = currencyRepository;
    }

    public record ExchangeRateView(Long id, Long currencyId, String currencyCode, String currencyName,
                                   String baseCurrencyCode, BigDecimal rate, LocalDate effectiveDate,
                                   String versionLabel, String status, String notes, Date createdDate) {
    }

    public record ExchangeRateSnapshot(String currencyCode, String baseCurrencyCode, BigDecimal rate,
                                       Long versionId, LocalDate effectiveDate) {
    }

    @Transactional(readOnly = true)
    public List<ExchangeRateView> findRates(Long currencyId) {
        SystemCurrency currency = requireCurrency(currencyId);
        return rateRepository.findByCurrency_IdAndDeletedFalseOrderByEffectiveDateDesc(currency.getId())
                .stream()
                .map(rate -> view(rate, currency))
                .toList();
    }

    @Transactional
    public ExchangeRateView addRate(Long currencyId, CreateCurrencyExchangeRateCommand command) {
        SystemCurrency currency = requireCurrency(currencyId);
        if (currency.isDefaultCurrency()) {
            throw new InvalidRequestException("The base currency always has an exchange rate of 1");
        }
        if (command == null || command.getRate() == null || command.getRate().signum() <= 0) {
            throw new InvalidRequestException("A positive exchange rate is required");
        }
        LocalDate effectiveDate = command.getEffectiveDate() == null ? LocalDate.now() : command.getEffectiveDate();
        String baseCurrencyCode = baseCurrencyCode(command.getBaseCurrencyCode());

        CurrencyExchangeRate rate = rateRepository
                .findByCurrency_IdAndDeletedFalseAndEffectiveDate(currency.getId(), effectiveDate)
                .orElseGet(() -> {
                    CurrencyExchangeRate created = new CurrencyExchangeRate();
                    created.setCurrency(currency);
                    created.setEffectiveDate(effectiveDate);
                    created.setVersionLabel("v" + (rateRepository.countByCurrency_IdAndDeletedFalse(currency.getId()) + 1));
                    return created;
                });
        rate.setBaseCurrencyCode(baseCurrencyCode);
        rate.setRate(command.getRate());
        rate.setNotes(command.getNotes());
        rate.setStatus("ACTIVE");
        rate.setActive(true);
        rate.setDeleted(false);
        rate = rateRepository.save(rate);

        CurrencyExchangeRate latest = rateRepository
                .findFirstByCurrency_IdAndDeletedFalseOrderByEffectiveDateDesc(currency.getId())
                .orElse(rate);
        if (!effectiveDate.isBefore(latest.getEffectiveDate())) {
            currency.setExchangeRate(command.getRate());
            currency.setEffectiveDate(effectiveDate);
            currencyRepository.save(currency);
        }
        return view(rate, currency);
    }

    @Transactional
    public void recordInitialRate(SystemCurrency currency, BigDecimal rate, LocalDate effectiveDate) {
        if (currency == null || currency.isDefaultCurrency() || rate == null || rate.signum() <= 0) {
            return;
        }
        CreateCurrencyExchangeRateCommand command = new CreateCurrencyExchangeRateCommand();
        command.setRate(rate);
        command.setEffectiveDate(effectiveDate);
        addRate(currency.getId(), command);
    }

    @Transactional(readOnly = true)
    public ExchangeRateSnapshot resolve(String currencyCode, LocalDate date) {
        String baseCode = baseCurrencyCode(null);
        if (currencyCode == null || currencyCode.isBlank()
                || currencyCode.equalsIgnoreCase(baseCode)) {
            return new ExchangeRateSnapshot(baseCode, baseCode, BigDecimal.ONE, null,
                    date == null ? LocalDate.now() : date);
        }

        SystemCurrency currency = currencyRepository.findByCode(currencyCode.trim().toUpperCase(Locale.ROOT))
                .orElse(null);
        if (currency == null || currency.isDefaultCurrency()) {
            return new ExchangeRateSnapshot(currency == null ? currencyCode : currency.getCode(),
                    baseCode, BigDecimal.ONE, null, date == null ? LocalDate.now() : date);
        }

        LocalDate effectiveOn = date == null ? LocalDate.now() : date;
        CurrencyExchangeRate rate = rateRepository
                .findFirstByCurrency_IdAndDeletedFalseAndEffectiveDateLessThanEqualOrderByEffectiveDateDesc(
                        currency.getId(), effectiveOn)
                .or(() -> rateRepository.findFirstByCurrency_IdAndDeletedFalseOrderByEffectiveDateDesc(currency.getId()))
                .orElse(null);

        if (rate == null) {
            BigDecimal fallback = currency.getExchangeRate() == null ? BigDecimal.ONE : currency.getExchangeRate();
            return new ExchangeRateSnapshot(currency.getCode(), baseCode, fallback, null,
                    currency.getEffectiveDate());
        }
        return new ExchangeRateSnapshot(currency.getCode(), rate.getBaseCurrencyCode(), rate.getRate(),
                rate.getId(), rate.getEffectiveDate());
    }

    @Transactional(readOnly = true)
    public String baseCurrencyCode() {
        return baseCurrencyCode(null);
    }

    private String baseCurrencyCode(String fallback) {
        return currencyRepository.findByDefaultCurrencyTrue()
                .map(SystemCurrency::getCode)
                .filter(code -> code != null && !code.isBlank())
                .map(code -> code.toUpperCase(Locale.ROOT))
                .orElseGet(() -> fallback == null || fallback.isBlank() ? "USD" : fallback.toUpperCase(Locale.ROOT));
    }

    private SystemCurrency requireCurrency(Long currencyId) {
        if (currencyId == null) {
            throw new InvalidRequestException("Currency is required");
        }
        return currencyRepository.findById(currencyId)
                .orElseThrow(() -> new RecordNotFoundException("Currency not found: " + currencyId));
    }

    private ExchangeRateView view(CurrencyExchangeRate rate, SystemCurrency currency) {
        return new ExchangeRateView(rate.getId(), currency.getId(), currency.getCode(), currency.getName(),
                rate.getBaseCurrencyCode(), rate.getRate(), rate.getEffectiveDate(), rate.getVersionLabel(),
                rate.getStatus(), rate.getNotes(), rate.getCreatedDate());
    }
}
