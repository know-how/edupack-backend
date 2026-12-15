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
import org.springframework.stereotype.Service;

import java.util.List;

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
        validateAcademicYear(createAcademicYear);
        AdmissionSemester semester = resolveSemester(createAcademicYear.getSemester());

        AdmissionAcademicYear academicYear = AdmissionAcademicYear.fromCommand(createAcademicYear);
        academicYear.setSemester(List.of(semester));

        return admissionAcademicYearRepository.save(academicYear);
    }

    @Override
    public AdmissionAcademicYear update(CreateAcademicYear createAcademicYear) {
        validateAcademicYear(createAcademicYear);
        if (createAcademicYear.getId() == null) {
            throw new InvalidRequestException("Academic year id should be provided");
        }
        AdmissionSemester semester = resolveSemester(createAcademicYear.getSemester());

        AdmissionAcademicYear academicYear = findById(createAcademicYear.getId());
        academicYear.update(createAcademicYear);
        academicYear.setSemester(List.of(semester));

        return admissionAcademicYearRepository.save(academicYear);
    }

    @Override
    protected Class<AdmissionAcademicYear> getEntityClass() {
        return AdmissionAcademicYear.class;
    }

    private void validateAcademicYear(CreateAcademicYear createAcademicYear) {
        if (createAcademicYear.getYear() == null) {
            throw new InvalidRequestException("Academic year should be provided");
        }
        if (createAcademicYear.getSemester() <= 0) {
            throw new InvalidRequestException("Please select a semester");
        }
        if (createAcademicYear.getSemester_start() == null || createAcademicYear.getSemester_end() == null) {
            throw new InvalidRequestException("Semester start and end dates should be provided");
        }
    }

    private AdmissionSemester resolveSemester(long semesterId) {
        return admissionSemesterRepository.findById(semesterId)
                .orElseThrow(() -> new InvalidRequestException("Semester " + semesterId + " does not exist"));
    }
}
