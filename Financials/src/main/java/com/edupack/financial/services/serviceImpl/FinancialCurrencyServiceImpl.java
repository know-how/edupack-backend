package com.edupack.financial.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainService;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.financial.Model.FinancialCurrency;
import com.edupack.financial.Repositories.FinancialCurrencyRepository;
import com.edupack.financial.services.FinancialCurrencyService;
import com.edupack.financial.services.command.CreateFinancialCurrency;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.financial.services.serviceImpl
 * @DATE : 08/28/2025
 */
public class FinancialCurrencyServiceImpl
        extends DomainServiceImpl<FinancialCurrency, CreateFinancialCurrency, CreateFinancialCurrency> implements
        FinancialCurrencyService {

    private final FinancialCurrencyRepository financialCurrencyRepository;

    public FinancialCurrencyServiceImpl(FinancialCurrencyRepository financialCurrencyRepository) {
        super(financialCurrencyRepository);
        this.financialCurrencyRepository = financialCurrencyRepository;
    }

    @Override
    protected Class<FinancialCurrency> getEntityClass() {
        return null;
    }

    @Override
    public FinancialCurrency create(CreateFinancialCurrency createFinancialCurrency) {
        try {
            if (financialCurrencyRepository.existsByTitleOrCode(createFinancialCurrency.getTitle(),
                    createFinancialCurrency.getCode())) {
                throw new InvalidRequestException("Currency already exists");
            }
            FinancialCurrency currency = FinancialCurrency.fromCommand(createFinancialCurrency);
            return financialCurrencyRepository.save(currency);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public FinancialCurrency update(CreateFinancialCurrency createFinancialCurrency) {
        return null;
    }
}
