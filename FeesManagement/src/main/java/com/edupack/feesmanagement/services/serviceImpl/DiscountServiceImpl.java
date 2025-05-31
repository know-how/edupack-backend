package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.feesmanagement.Models.Discount;
import com.edupack.feesmanagement.services.DiscountService;
import com.edupack.feesmanagement.services.commands.CreateDiscountCommand;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.serviceImpl
 * @DATE : 04/28/2025
 */
@Service
public class DiscountServiceImpl extends DomainServiceImpl<Discount, CreateDiscountCommand, CreateDiscountCommand> implements DiscountService {
}
