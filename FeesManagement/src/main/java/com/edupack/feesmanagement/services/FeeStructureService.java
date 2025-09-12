package com.edupack.feesmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.services.commands.CreateFeeStructure;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services
 * @DATE : 06/24/2025
 */
public interface FeeStructureService extends DomainService<FeeStructure, CreateFeeStructure,CreateFeeStructure> {
}
