package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Repositories.AdmissionProgramRepository;
import com.edupack.admission.services.AdmissionProgramService;
import com.edupack.admission.services.commands.CreateAdmissionProgram;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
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
    private final CurriculumProgramRepository curriculumProgramRepository;

    public AdmissionProgramServiceImpl(AdmissionProgramRepository admissionProgramRepository,
                                       CurriculumProgramRepository curriculumProgramRepository) {
        super(admissionProgramRepository);
        this.admissionProgramRepository = admissionProgramRepository;
        this.curriculumProgramRepository = curriculumProgramRepository;
    }

    @Override
    protected Class<AdmissionProgram> getEntityClass() {
        return AdmissionProgram.class;
    }

    @Override
    public AdmissionProgram create(CreateAdmissionProgram createAdmissionProgram) {
        CurriculumProgram curriculumProgram = resolveProgram(createAdmissionProgram.getProgram());

        AdmissionProgram admissionProgram = new AdmissionProgram();
        admissionProgram.update(createAdmissionProgram);
        admissionProgram.setProgram(curriculumProgram);

        return admissionProgramRepository.save(admissionProgram);
    }

    @Override
    public AdmissionProgram update(CreateAdmissionProgram createAdmissionProgram) {
        if (createAdmissionProgram.getId() == null) {
            throw new InvalidRequestException("Program id should be provided");
        }
        AdmissionProgram admissionProgram = findById(createAdmissionProgram.getId());

        admissionProgram.update(createAdmissionProgram);
        if (createAdmissionProgram.getProgram() != null) {
            admissionProgram.setProgram(resolveProgram(createAdmissionProgram.getProgram()));
        }

        return admissionProgramRepository.save(admissionProgram);
    }

    private CurriculumProgram resolveProgram(Long programId) {
        if (programId == null) {
            throw new InvalidRequestException("Admission programme should be provided");
        }
        return curriculumProgramRepository.findById(programId)
                .orElseThrow(() -> new InvalidRequestException("Curriculum programme " + programId + " does not exist"));
    }
}
