package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Repositories.AdmissionProgramRepository;
import com.edupack.admission.services.AdmissionProgramService;
import com.edupack.admission.services.commands.CreateAdmissionProgram;
import com.edupack.commons.service.DomainServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.admission.services.serviceImpl
 * @DATE : 01/17/2025
 */
@Service
public class AdmissionProgramServiceImpl extends DomainServiceImpl<AdmissionProgram, CreateAdmissionProgram,CreateAdmissionProgram> implements
        AdmissionProgramService {
    private final AdmissionProgramRepository admissionProgramRepository;

    public AdmissionProgramServiceImpl(AdmissionProgramRepository admissionProgramRepository) {
        super(admissionProgramRepository);
        this.admissionProgramRepository = admissionProgramRepository;
    }

    @Override
    protected Class<AdmissionProgram> getEntityClass() {
        return null;
    }

    @Override
    public AdmissionProgram create(CreateAdmissionProgram createAdmissionProgram) {
        return null;
    }

    @Override
    public AdmissionProgram update(CreateAdmissionProgram createAdmissionProgram) {
        return null;
    }
}
