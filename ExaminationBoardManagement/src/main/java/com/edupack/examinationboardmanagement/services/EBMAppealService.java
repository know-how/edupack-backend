package com.edupack.examinationboardmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.examinationboardmanagement.Models.EBMAppeal;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMAppeal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services
 * @DATE : 06/22/2025
 */
public interface EBMAppealService extends DomainService<EBMAppeal, CreateEBMAppeal,CreateEBMAppeal> {
}
