package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.services.commands.CreateAcademicYear;
import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.admission.Repositories.AdmissionSemesterRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.admission.services.AdmissionAcademicYearService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.ServiceImpl
 * @Date 12/11/2022
 */
@Slf4j
@Service
public class AdmissionAcademicYearServiceImpl extends DomainServiceImpl<AdmissionAcademicYear, CreateAcademicYear,CreateAcademicYear> implements
        AdmissionAcademicYearService {

    private final AdmissionAcademicYearRepository admissionAcademicYearRepository;
    private final AdmissionSemesterRepository admissionSemesterRepository;

    public AdmissionAcademicYearServiceImpl(AdmissionAcademicYearRepository admissionAcademicYearRepository, AdmissionSemesterRepository admissionSemesterRepository) {
        super(admissionAcademicYearRepository);
        this.admissionAcademicYearRepository = admissionAcademicYearRepository;
        this.admissionSemesterRepository = admissionSemesterRepository;
    }

    @Override
    public AdmissionAcademicYear create(CreateAcademicYear createAcademicYear) {
        validate(createAcademicYear);
        val semester = admissionSemesterRepository.getReferenceById(createAcademicYear.getSemester());
        if(admissionAcademicYearRepository.existsByYearAndSemester_Id(createAcademicYear.getYear(),createAcademicYear.getSemester())){
            throw new InvalidRequestException("Academic year with same semester exists");
        }

        val academicYear = AdmissionAcademicYear.fromCommand(createAcademicYear);

        academicYear.setSemester((List<AdmissionSemester>) semester);

        return academicYear;
    }

    @Override
    public AdmissionAcademicYear update(CreateAcademicYear createAcademicYear) {
        validate(createAcademicYear);
        val semester = admissionSemesterRepository.getReferenceById(createAcademicYear.getSemester());
        if(admissionAcademicYearRepository.existsByYearAndSemester_Id(createAcademicYear.getYear(),createAcademicYear.getSemester())){
            throw new InvalidRequestException("Academic year with same semester exists");
        }

        val academicYear = findById(createAcademicYear.getId());

        academicYear.setSemester((List<AdmissionSemester>) semester);

        return academicYear;
    }

    @Override
    protected Class<AdmissionAcademicYear> getEntityClass() {
        return null;
    }
    /* Created by knowhow on 12/11/2022 */
}
 