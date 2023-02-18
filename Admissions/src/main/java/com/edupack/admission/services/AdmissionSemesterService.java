package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.commons.service.DomainService;
import com.edupack.admission.services.commands.CreateSemester;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 12/11/2022
 */
@Service
public interface AdmissionSemesterService extends DomainService<AdmissionSemester,CreateSemester, CreateSemester> {
}
