package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.commons.service.DomainService;
import com.edupack.admission.services.commands.CreateProgramCommand;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 11/11/2022
 */
@Service
public interface AdmissionProgramService extends DomainService<AdmissionProgram, CreateProgramCommand,CreateProgramCommand> {
}
