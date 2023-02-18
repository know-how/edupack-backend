package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionStageApprover;
import com.edupack.commons.service.DomainService;
import com.edupack.admission.services.commands.CreateStageApprover;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 11/11/2022
 */
@Service
public interface AdmissionStageApproverService extends DomainService<AdmissionStageApprover, CreateStageApprover,CreateStageApprover> {
}
