package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.commons.service.DomainService;
import com.edupack.admission.services.commands.CreateStudentCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 11/11/2022
 */
public interface AdmissionStudentService extends DomainService<AdmissionStudent, CreateStudentCommand, CreateStudentCommand> {

    Page<AdmissionStudent> findByApplicationStatus(ApplictionProgress status, Pageable pageable, String search);
}
