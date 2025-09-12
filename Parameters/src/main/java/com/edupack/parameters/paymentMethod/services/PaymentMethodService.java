package com.edupack.parameters.paymentMethod.services;

import com.edupack.commons.service.DomainService;
import com.edupack.parameters.paymentMethod.Models.PaymentMethod;
import com.edupack.parameters.paymentMethod.services.commands.CreatePaymentMethod;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.paymentMethod.services
 * @DATE : 06/28/2025
 */
public interface PaymentMethodService extends DomainService<PaymentMethod, CreatePaymentMethod,CreatePaymentMethod> {
}
