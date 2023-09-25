package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.commons.service.DomainService;
import com.edupack.admission.services.commands.CreateAcademicYear;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 12/11/2022
 */
//@Service
public interface AdmissionAcademicYearService extends DomainService<AdmissionAcademicYear, CreateAcademicYear, CreateAcademicYear> {
}
