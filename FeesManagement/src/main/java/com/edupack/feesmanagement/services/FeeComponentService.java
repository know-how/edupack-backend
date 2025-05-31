package com.edupack.feesmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.feesmanagement.Models.FeeComponent;
import com.edupack.feesmanagement.services.commands.CreateFeeComponent;
import com.edupack.feesmanagement.services.commands.CreateFeeType;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services
 * @DATE : 04/28/2025
 */
public interface FeeComponentService extends DomainService<FeeComponent, CreateFeeComponent, CreateFeeComponent> {
}
