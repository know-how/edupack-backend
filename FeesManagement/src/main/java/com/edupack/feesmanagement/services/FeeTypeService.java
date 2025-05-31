package com.edupack.feesmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.feesmanagement.Models.FeeType;
import com.edupack.feesmanagement.services.commands.CreateFeeType;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services
 * @DATE : 04/28/2025
 */
public interface FeeTypeService extends DomainService<FeeType,CreateFeeType, CreateFeeType> {
}
