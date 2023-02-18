package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.service.DomainService;
import com.edupack.admission.services.commands.CreateStudentCommand;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 11/11/2022
 */
@Service
public interface AdmissionStudentService extends DomainService<AdmissionStudent, CreateStudentCommand, CreateStudentCommand> {
}
