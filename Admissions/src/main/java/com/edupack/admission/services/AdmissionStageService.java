package com.edupack.admission.services;

import com.edupack.admission.services.commands.CreateStageCommand;
import com.edupack.admission.Models.AdmissionStage;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 11/11/2022
 */
@Service
public interface AdmissionStageService extends DomainService<AdmissionStage, CreateStageCommand, CreateStageCommand> {
}
