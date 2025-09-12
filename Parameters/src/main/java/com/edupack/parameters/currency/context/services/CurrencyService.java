package com.edupack.parameters.currency.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.parameters.currency.context.services.commands.CreateSystemCurrencyCommand;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.services.commands.UpdateCurrencyCommand;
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
public interface CurrencyService extends DomainService<SystemCurrency, CreateSystemCurrencyCommand, UpdateCurrencyCommand> {

    SystemCurrency findByCode(String currencyCode);

//    CurrencyConversion convert(double amount, String fromCurrencyCode, String toCurrencyCode);
//
//    CurrencyConversion convert(double amount, Currency fromCurrency, Currency toCurrency);

    Optional<SystemCurrency> findDefault();

    Page<SystemCurrency> findAllActive(Pageable pageable);

    Collection<SystemCurrency> findAllActive();
}
