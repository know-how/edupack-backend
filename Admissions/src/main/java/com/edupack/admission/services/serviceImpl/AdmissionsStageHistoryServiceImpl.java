package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.Models.AdmissionStageHistory;
import com.edupack.admission.Repositories.AdmissionStageHistoryRepository;
import com.edupack.admission.Repositories.AdmissionStageRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.admission.services.commands.CreateStageHistory;
import com.edupack.admission.services.AdmissionStageHistoryService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.ServiceImpl
 * @Date 11/11/2022
 */
@Slf4j
@Service
public class AdmissionsStageHistoryServiceImpl extends DomainServiceImpl<AdmissionStageHistory, CreateStageHistory, CreateStageHistory>
implements AdmissionStageHistoryService {
    private final AdmissionStageHistoryRepository admissionStageHistoryRepository;
    private final AdmissionStageRepository admissionStageRepository;
    private final AdmissionStudentRepository admissionStudentRepository;
    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;

    public AdmissionsStageHistoryServiceImpl(AdmissionStageHistoryRepository admissionStageHistoryRepository,
                                             AdmissionStageRepository admissionStageRepository,
                                             AdmissionStudentRepository admissionStudentRepository,
                                             HumanResourceEmployeeRepository humanResourceEmployeeRepository)
    {
        super(admissionStageHistoryRepository);
        this.admissionStageHistoryRepository = admissionStageHistoryRepository;
        this.admissionStageRepository = admissionStageRepository;
        this.admissionStudentRepository = admissionStudentRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
    }

    @Override
    public AdmissionStageHistory create(CreateStageHistory createStageHistory) {
        validate(createStageHistory);

        var stage = admissionStageRepository.getReferenceById(createStageHistory.getStage());
        var student = admissionStudentRepository.getReferenceById(createStageHistory.getStudent());
        var employee = humanResourceEmployeeRepository.getReferenceById(createStageHistory.getEmployee());

        val history = AdmissionStageHistory.fromCommand(createStageHistory);

        history.setStage(stage);
        history.setStudent(student);
        history.setEmployee(employee);

        admissionStageHistoryRepository.save(history);
        return history;
    }

    @Override
    public AdmissionStageHistory update(CreateStageHistory createStageHistory) {
        return null;
    }

    @Override
    protected Class<AdmissionStageHistory> getEntityClass() {
        return null;
    }

    @Override
    public AdmissionStageHistory findByStudent(Long studentId) {
        val student = admissionStudentRepository.findById(studentId)
                .orElseThrow(()-> new RecordNotFoundException("Student not found"));
        return admissionStageHistoryRepository.findByStudent(student)
                .orElseThrow(()->new RecordNotFoundException(""));
    }

}
 