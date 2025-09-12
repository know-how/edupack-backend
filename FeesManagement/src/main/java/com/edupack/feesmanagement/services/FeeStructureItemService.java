package com.edupack.feesmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.feesmanagement.services.commands.CreateFeeStructureItem;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services
 * @DATE : 06/24/2025
 */
public interface FeeStructureItemService extends DomainService<FeeStructureItem, CreateFeeStructureItem,CreateFeeStructureItem> {
}
