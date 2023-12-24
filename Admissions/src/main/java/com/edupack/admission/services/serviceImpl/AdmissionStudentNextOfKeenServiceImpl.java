package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.services.AdmissionStudentNextOfKeenService;
import com.edupack.admission.services.commands.CreateStudentNextOfKeen;
import com.edupack.admission.Models.AdmissionStudentNextOfKeen;
import com.edupack.admission.Repositories.AdmissionStudentNextOfKeenRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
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
public class AdmissionStudentNextOfKeenServiceImpl extends DomainServiceImpl<AdmissionStudentNextOfKeen, CreateStudentNextOfKeen,CreateStudentNextOfKeen> implements AdmissionStudentNextOfKeenService {
    /* Created by knowhow on 12/11/2022 */

    AdmissionStudentNextOfKeenRepository admissionStudentNextOfKeenRepository;
    AdmissionStudentRepository admissionStudentRepository;

    public AdmissionStudentNextOfKeenServiceImpl(AdmissionStudentNextOfKeenRepository admissionStudentNextOfKeenRepository,
                                                     AdmissionStudentRepository admissionStudentRepository){
        super(admissionStudentNextOfKeenRepository);
        this.admissionStudentNextOfKeenRepository = admissionStudentNextOfKeenRepository;
        this.admissionStudentRepository = admissionStudentRepository;
    }

    @Override
    protected Class getEntityClass() {
        return null;
    }

    @Override
    public AdmissionStudentNextOfKeen create(CreateStudentNextOfKeen createStudentNextOfKeen) {
        validate(createStudentNextOfKeen);

        if(admissionStudentNextOfKeenRepository.existsByStudentAndFullname(createStudentNextOfKeen.getStudent(), createStudentNextOfKeen.getFullname())){
            throw new InvalidRequestException("Next of keen with same Data exists");
        }

        val student = admissionStudentRepository.getReferenceById(createStudentNextOfKeen.getStudent());

        val nextOfKeen = AdmissionStudentNextOfKeen.fromCommand(createStudentNextOfKeen);

        nextOfKeen.setStudent(student);

        admissionStudentNextOfKeenRepository.save(nextOfKeen);

        return nextOfKeen;
    }

    @Override
    public AdmissionStudentNextOfKeen update(CreateStudentNextOfKeen updateStudentNextOfKeen) {
        validate(updateStudentNextOfKeen);

        val nextOfKeenExists = admissionStudentNextOfKeenRepository.existsById(updateStudentNextOfKeen.getId());

        if(nextOfKeenExists){
            throw new InvalidRequestException("Another Student with same details already exists");
        }

        val nextOfKeen = findById(updateStudentNextOfKeen.getId());

        nextOfKeen.update(updateStudentNextOfKeen);

        return nextOfKeen;
    }
}
 