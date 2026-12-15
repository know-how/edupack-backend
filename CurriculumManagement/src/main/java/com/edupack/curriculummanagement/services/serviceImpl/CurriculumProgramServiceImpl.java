package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.services.CurriculumProgramService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumProgram;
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
public class CurriculumProgramServiceImpl extends DomainServiceImpl<CurriculumProgram, CreateCurriculumProgram, CreateCurriculumProgram> implements CurriculumProgramService {
    /* Created by knowhow on 10/11/2022 */

//    @Autowired
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final CurriculumOutcomeRepository curriculumOutcomeRepository;
    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;

    public CurriculumProgramServiceImpl(CurriculumProgramRepository curriculumProgramRepository,
                                        CurriculumOutcomeRepository curriculumOutcomeRepository,
                                        HumanResourceSubDepartmentService humanResourceSubDepartmentService
    ) {
        super(curriculumProgramRepository);
        this.curriculumProgramRepository = curriculumProgramRepository;
        this.curriculumOutcomeRepository = curriculumOutcomeRepository;
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
    }

    @Override
    public CurriculumProgram create(CreateCurriculumProgram createCurriculumProgram){
        try{
//            validate(createCurriculumProgram);
            if (curriculumProgramRepository.existsByNameOrCode(createCurriculumProgram.getName(), createCurriculumProgram.getCode())) {
                throw new InvalidRequestException("Program   with the same name [" + createCurriculumProgram.getName() +  "] " +
                        "already exist");
            }

            val sub_department = humanResourceSubDepartmentService.findById(createCurriculumProgram.getSubDepartment());

            val program = CurriculumProgram.fromCommand(createCurriculumProgram);

            program.setSubDepartment(sub_department);
            program.setStudyMode(createCurriculumProgram.getStudyMode());
            applyOutcome(program, createCurriculumProgram.getCurriculumOutcome());

            return curriculumProgramRepository.save(program);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }

    }


    @Override
    public CurriculumProgram update(CreateCurriculumProgram updateProgramCommand){
        try{
            validate(updateProgramCommand);

            val programExists = curriculumProgramRepository.existsByNameAndIdIsNot(updateProgramCommand.getName(), updateProgramCommand.getId());

            if(programExists){
                throw new InvalidRequestException("Another program with same name already exists");
            }

            val program = findById(updateProgramCommand.getId());
            val sub_department = humanResourceSubDepartmentService.findById(updateProgramCommand.getSubDepartment());

            program.update(updateProgramCommand);
            program.setSubDepartment(sub_department);
            program.setStudyMode(updateProgramCommand.getStudyMode());
            applyOutcome(program, updateProgramCommand.getCurriculumOutcome());

            return curriculumProgramRepository.save(program);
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

    private void applyOutcome(CurriculumProgram program, Long outcomeId) {
        if (outcomeId == null) {
            program.setCurriculumOutcome(null);
            return;
        }
        CurriculumOutcome outcome = curriculumOutcomeRepository.findById(outcomeId)
                .orElseThrow(() -> new InvalidRequestException("Curriculum outcome " + outcomeId + " does not exist"));
        program.setCurriculumOutcome(outcome);
    }
}
 