package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.services.CurriculumProgramService;
import com.edupack.curriculummanagement.services.commands.CreateProgramCommand;
import com.edupack.Hr.context.services.HumanResourceSubDepartmentService;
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
public class CurriculumProgramServiceImpl extends DomainServiceImpl<CurriculumProgram, CreateProgramCommand,CreateProgramCommand> implements CurriculumProgramService {
    /* Created by knowhow on 10/11/2022 */

//    @Autowired
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;

    public CurriculumProgramServiceImpl(CurriculumProgramRepository curriculumProgramRepository,
                                        HumanResourceSubDepartmentService humanResourceSubDepartmentService
    ) {
        super(curriculumProgramRepository);
        this.curriculumProgramRepository = curriculumProgramRepository;
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
    }

    @Override
    public CurriculumProgram create(CreateProgramCommand createProgramCommand){
        try{
            validate(createProgramCommand);
            if (curriculumProgramRepository.existsByNameOrCode(createProgramCommand.getName(), createProgramCommand.getCode())) {
                throw new InvalidRequestException("Programe with the same name [" + createProgramCommand.getName() +  "] " +
                        "already exist");
            }

//        if (userDao.existsByEmail(createUserCommand.getEmail())) {
//            throw new InvalidRequestException("User with the same email [" + createUserCommand.getEmail() + "] " +
//                    "already exist");
//        }

            val sub_department = humanResourceSubDepartmentService.findById(createProgramCommand.getSubDepartment());

            val program = CurriculumProgram.fromCommand(createProgramCommand);

            program.setSubDepartment(sub_department);

            return curriculumProgramRepository.save(program);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }

    }


    @Override
    public CurriculumProgram update(CreateProgramCommand updateProgramCommand){
        try{
            validate(updateProgramCommand);

            val programExists = curriculumProgramRepository.existsByNameAndIdIsNot(updateProgramCommand.getName(), updateProgramCommand.getId());

            if(programExists){
                throw new InvalidRequestException("Another program with same name already exists");
            }

            val program = findById(updateProgramCommand.getId());

            program.update(updateProgramCommand);

            return program;
        }catch(Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<CurriculumProgram> getEntityClass() {
        return null;
    }
}
 