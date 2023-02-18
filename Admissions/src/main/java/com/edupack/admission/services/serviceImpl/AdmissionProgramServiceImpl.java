package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Repositories.AdmissionProgramRepository;
import com.edupack.admission.services.AdmissionProgramService;
import com.edupack.admission.services.commands.CreateProgramCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.services.HumanResourceSubDepartmentService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 10/11/2022
 */
@Service
@Slf4j
public class AdmissionProgramServiceImpl extends DomainServiceImpl<AdmissionProgram,CreateProgramCommand,CreateProgramCommand> implements AdmissionProgramService {
    /* Created by knowhow on 10/11/2022 */

//    @Autowired
    private final AdmissionProgramRepository admissionProgramRepository;
    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;

    public AdmissionProgramServiceImpl(AdmissionProgramRepository admissionProgramRepository,
                                       HumanResourceSubDepartmentService humanResourceSubDepartmentService
    ) {
        super(admissionProgramRepository);
        this.admissionProgramRepository = admissionProgramRepository;
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
    }

    @Override
    public AdmissionProgram create(CreateProgramCommand createProgramCommand){
        validate(createProgramCommand);
        if (admissionProgramRepository.existsByNameOrCode(createProgramCommand.getName(), createProgramCommand.getCode())) {
            throw new InvalidRequestException("Programe with the same name [" + createProgramCommand.getName() +  "] " +
                    "already exist");
        }

//        if (userDao.existsByEmail(createUserCommand.getEmail())) {
//            throw new InvalidRequestException("User with the same email [" + createUserCommand.getEmail() + "] " +
//                    "already exist");
//        }

        val sub_department = humanResourceSubDepartmentService.findById(createProgramCommand.getSubDepartment());

        val program = AdmissionProgram.fromCommand(createProgramCommand);

        program.setSubDepartment(sub_department);

        return admissionProgramRepository.save(program);
    }


    @Override
    public AdmissionProgram update(CreateProgramCommand updateProgramCommand){
        validate(updateProgramCommand);

        val programExists = admissionProgramRepository.existsByNameAndIdIsNot(updateProgramCommand.getName(), updateProgramCommand.getId());

        if(programExists){
            throw new InvalidRequestException("Another program with same name already exists");
        }

        val program = findById(updateProgramCommand.getId());

        program.update(updateProgramCommand);

        return program;
    }

    @Override
    protected Class<AdmissionProgram> getEntityClass() {
        return null;
    }
}
 