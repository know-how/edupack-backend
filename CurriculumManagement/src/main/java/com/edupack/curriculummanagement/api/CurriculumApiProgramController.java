package com.edupack.curriculummanagement.api;

import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.Repositories.HumanResourceSubDepartmentRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumProgram;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/programs")
@RequiredArgsConstructor
public class CurriculumApiProgramController {

    private final CurriculumProgramRepository programRepository;
    private final CurriculumOutcomeRepository outcomeRepository;
    private final HumanResourceSubDepartmentRepository subDepartmentRepository;

    @GetMapping
    public Page<CurriculumProgram> page(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(defaultValue = "") String searchQuery,
                                        @RequestParam(defaultValue = "id,asc") String[] sort) {
        return programRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumProgram> all() {
        return programRepository.findAll().stream().filter(program -> !program.isDeleted()).toList();
    }

    @GetMapping("/{id}")
    public CurriculumProgram byId(@PathVariable long id) {
        return find(id);
    }

    @GetMapping("/{id}/courses")
    public List<com.edupack.curriculummanagement.Models.CurriculumCourse> courses(@PathVariable long id) {
        return programRepository.findById(id)
                .map(program -> programCourseLookup(program.getId()))
                .orElseThrow(() -> new InvalidRequestException("Program " + id + " does not exist"));
    }

    @PostMapping
    public CurriculumProgram create(@RequestBody CreateCurriculumProgram command) {
        CurriculumProgram program = new CurriculumProgram();
        apply(program, command);
        return programRepository.save(program);
    }

    @PutMapping("/{id}")
    public CurriculumProgram update(@PathVariable long id, @RequestBody CreateCurriculumProgram command) {
        CurriculumProgram program = find(id);
        apply(program, command);
        return programRepository.save(program);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumProgram program = find(id);
        program.setDeleted(true);
        programRepository.save(program);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        programRepository.deleteById(id);
    }

    @GetMapping("/activate/{id}/{status}")
    public CurriculumProgram activate(@PathVariable long id, @PathVariable boolean status) {
        CurriculumProgram program = find(id);
        program.setActive(!status);
        return programRepository.save(program);
    }

    private CurriculumProgram find(long id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Program " + id + " does not exist"));
    }

    private void apply(CurriculumProgram program, CreateCurriculumProgram command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Program name should be provided");
        }
        if (command.getCode() == null || command.getCode().isBlank()) {
            throw new InvalidRequestException("Program code should be provided");
        }
        if (command.getSubDepartment() <= 0) {
            throw new InvalidRequestException("Sub department should be provided");
        }
        HumanResourceSubDepartment subDepartment = subDepartmentRepository.findById(command.getSubDepartment())
                .orElseThrow(() -> new InvalidRequestException("Sub department " + command.getSubDepartment() + " does not exist"));

        program.setName(command.getName());
        program.setCode(command.getCode());
        program.setDuration(command.getDuration());
        program.setStudyMode(command.getStudyMode());
        program.setDescription(command.getDescription());
        program.setSubDepartment(subDepartment);
        if (command.getCurriculumOutcome() != null) {
            CurriculumOutcome outcome = outcomeRepository.findById(command.getCurriculumOutcome())
                    .orElseThrow(() -> new InvalidRequestException("Outcome " + command.getCurriculumOutcome() + " does not exist"));
            program.setCurriculumOutcome(outcome);
        } else {
            program.setCurriculumOutcome(null);
        }
    }

    private List<com.edupack.curriculummanagement.Models.CurriculumCourse> programCourseLookup(long programId) {
        return courseRepository.findAllByCurriculumProgram_IdAndDeletedIsFalseOrderByCodeAsc(programId);
    }

    private final com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository courseRepository;
}
