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
    private final AdmissionSemesterRepository admissionSemesterrepository;
    public AdmissionSemesterServiceImpl( AdmissionSemesterRepository admissionSemesterrepository) {
        super(admissionSemesterrepository);
        this.admissionSemesterrepository = admissionSemesterrepository;
    }

    @Override
    public AdmissionSemester create(CreateSemester createSemester) {
        validate(createSemester);

        if (admissionSemesterrepository.name(createSemester.getName())) {
            throw new InvalidRequestException("Semester with the same name [" + createSemester.getName() +  "] " +
                    "already exist");
        }

        val semester = AdmissionSemester.fromCommand(createSemester);

        return admissionSemesterrepository.save(semester);
    }

    @Override
    public AdmissionSemester update(CreateSemester createSemester) {
        validate(createSemester);

        val semesterExists = admissionSemesterrepository.existsByNameAndIdIsNot(createSemester.getName(), createSemester.getId());

        if(semesterExists){
            throw new InvalidRequestException("Another semester with same name already exists");
        }

        val semester = findById(createSemester.getId());

        semester.update(createSemester);

        return semester;
    }

    @Override
    protected Class<AdmissionSemester> getEntityClass() {
        return null;
    }
    /* Created by knowhow on 12/11/2022 */
}
 