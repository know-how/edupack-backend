package com.edupack.feesmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.services.commands.CreateFeeItem;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services
 * @DATE : 06/24/2025
 */
public interface FeeItemService extends DomainService<FeeItem,CreateFeeItem, CreateFeeItem> {
}
