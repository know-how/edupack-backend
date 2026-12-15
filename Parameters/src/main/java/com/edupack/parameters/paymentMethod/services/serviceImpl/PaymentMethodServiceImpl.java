package com.edupack.parameters.paymentMethod.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import com.edupack.parameters.paymentMethod.Models.PaymentMethod;
import com.edupack.parameters.paymentMethod.Repositories.PaymentMethodRepository;
import com.edupack.parameters.paymentMethod.services.PaymentMethodService;
import com.edupack.parameters.paymentMethod.services.commands.CreatePaymentMethod;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.paymentMethod.services.serviceImpl
 * @DATE : 06/28/2025
 */
@Service
public class PaymentMethodServiceImpl extends DomainServiceImpl<PaymentMethod,CreatePaymentMethod,CreatePaymentMethod> implements
        PaymentMethodService {
    private final PaymentMethodRepository paymentMethodRepository;
    private final SystemCurrencyRepository systemCurrencyRepository;

    public PaymentMethodServiceImpl(PaymentMethodRepository paymentMethodRepository, SystemCurrencyRepository systemCurrencyRepository) {
        super(paymentMethodRepository);
        this.paymentMethodRepository = paymentMethodRepository;
        this.systemCurrencyRepository = systemCurrencyRepository;
    }

    @Override
    protected Class<PaymentMethod> getEntityClass() {
        return PaymentMethod.class;
    }

    @Override
    public PaymentMethod create(CreatePaymentMethod createPaymentMethod) {
        try{
            val currency = systemCurrencyRepository.findById(createPaymentMethod.getCurrency())
                    .orElseThrow(()->new InvalidRequestException("Currency not found"));
            val paymentMethod = PaymentMethod.fromCommand(createPaymentMethod);
            paymentMethod.setSystemCurrency(currency);
            return paymentMethodRepository.save(paymentMethod);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public PaymentMethod update(CreatePaymentMethod createPaymentMethod) {
        try{
            val currency = systemCurrencyRepository.findById(createPaymentMethod.getCurrency())
                    .orElseThrow(()->new InvalidRequestException("Currency not found"));
            val paymentMethod = findById(createPaymentMethod.getId());
            paymentMethod.update(createPaymentMethod);
            paymentMethod.setSystemCurrency(currency);
            return paymentMethodRepository.save(paymentMethod);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
