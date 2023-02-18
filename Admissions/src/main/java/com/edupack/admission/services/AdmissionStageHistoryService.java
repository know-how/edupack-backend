package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionStageHistory;
import com.edupack.commons.service.DomainService;
import com.edupack.admission.services.commands.CreateStageHistory;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 11/11/2022
 */
@Service
public interface AdmissionStageHistoryService extends DomainService<AdmissionStageHistory, CreateStageHistory,CreateStageHistory> {
    Optional<AdmissionStageHistory> findByStudent(long studentId);
}
