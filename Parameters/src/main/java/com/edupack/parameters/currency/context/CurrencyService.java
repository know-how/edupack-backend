package com.edupack.parameters.currency.context;

import com.edupack.commons.service.DomainService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
@Service
public interface CurrencyService extends DomainService<Currency, CreateCurrencyCommand, UpdateCurrencyCommand> {

    Currency findByCode(String currencyCode);

    CurrencyConversion convert(double amount, String fromCurrencyCode, String toCurrencyCode);

    CurrencyConversion convert(double amount, Currency fromCurrency, Currency toCurrency);

    Optional<Currency> findDefault();

    Page<Currency> findAllActive(Pageable pageable);

    Collection<Currency> findAllActive();
}
