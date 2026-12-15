package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.services.AdmissionSemesterService;
import com.edupack.admission.services.commands.CreateSemester;
import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.Repositories.AdmissionSemesterRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.ServiceImpl
 * @Date 12/11/2022
 */
@Slf4j
@Service
public class AdmissionSemesterServiceImpl extends DomainServiceImpl<AdmissionSemester, CreateSemester,CreateSemester> implements AdmissionSemesterService {
    private final AdmissionSemesterRepository admissionSemesterRepository;
    public AdmissionSemesterServiceImpl( AdmissionSemesterRepository admissionSemesterRepository) {
        super(admissionSemesterRepository);
        this.admissionSemesterRepository = admissionSemesterRepository;
    }

    @Override
    @Transactional
    public AdmissionSemester create(CreateSemester createSemester) {
        validate(createSemester);

        if (admissionSemesterRepository.name(createSemester.getName())) {
            throw new InvalidRequestException("Semester with the same name [" + createSemester.getName() +  "] " +
                    "already exist");
        }

        val semester = AdmissionSemester.fromCommand(createSemester);

        return admissionSemesterRepository.save(semester);
    }

    @Override
    @Transactional
    public AdmissionSemester update(CreateSemester createSemester) {
        validate(createSemester);

        val semesterExists = admissionSemesterRepository.existsByNameAndIdIsNot(createSemester.getName(), createSemester.getId());

        if(semesterExists){
            throw new InvalidRequestException("Another semester with same name already exists");
        }

        val semester = findById(createSemester.getId());

        semester.update(createSemester);
        return admissionSemesterRepository.save(semester);
    }

    @Override
    protected Class<AdmissionSemester> getEntityClass() {
        return AdmissionSemester.class;
    }
    /* Created by knowhow on 12/11/2022 */
}
 