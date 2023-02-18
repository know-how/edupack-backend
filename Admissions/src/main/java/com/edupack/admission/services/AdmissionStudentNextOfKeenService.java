package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionStudentNextOfKeen;
import com.edupack.commons.service.DomainService;
import com.edupack.admission.services.commands.CreateStudentNextOfKeen;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 12/11/2022
 */
@Service
public interface AdmissionStudentNextOfKeenService extends DomainService<AdmissionStudentNextOfKeen, CreateStudentNextOfKeen, CreateStudentNextOfKeen> {
}
