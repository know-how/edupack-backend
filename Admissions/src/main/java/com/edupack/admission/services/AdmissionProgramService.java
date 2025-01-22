package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.services.commands.CreateAdmissionProgram;
import com.edupack.commons.service.DomainService;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.admission.services
 * @DATE : 01/17/2025
 */

public interface AdmissionProgramService extends DomainService<AdmissionProgram, CreateAdmissionProgram, CreateAdmissionProgram> {
}
