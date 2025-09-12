package com.edupack.financial.services;

import com.edupack.commons.service.DomainService;
import com.edupack.financial.Model.FinancialCurrency;
import com.edupack.financial.services.command.CreateFinancialCurrency;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.financial.services.serviceImpl
 * @DATE : 08/28/2025
 */
public interface FinancialCurrencyService extends DomainService<FinancialCurrency, CreateFinancialCurrency,CreateFinancialCurrency> {
}
