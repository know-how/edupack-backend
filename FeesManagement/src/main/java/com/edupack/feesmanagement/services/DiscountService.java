package com.edupack.feesmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.feesmanagement.Models.Discount;
import com.edupack.feesmanagement.services.commands.CreateDiscountCommand;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services
 * @DATE : 04/28/2025
 */
public interface DiscountService extends DomainService<Discount, CreateDiscountCommand, CreateDiscountCommand> {
}
