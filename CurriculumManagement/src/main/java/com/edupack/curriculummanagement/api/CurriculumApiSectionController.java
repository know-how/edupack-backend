package com.edupack.curriculummanagement.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumCourseSection;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumCoursesSectionRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseSection;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/courses/sections")
@RequiredArgsConstructor
public class CurriculumApiSectionController {

    private final CurriculumCoursesSectionRepository sectionRepository;
    private final CurriculumProgramRepository programRepository;
    private final CurriculumOutcomeRepository outcomeRepository;
    private final HumanResourceEmployeeRepository employeeRepository;

    @GetMapping
    public Page<CurriculumCourseSection> page(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(defaultValue = "") String searchQuery,
                                              @RequestParam(defaultValue = "id,asc") String[] sort) {
        return sectionRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumCourseSection> all() {
        return sectionRepository.findAll().stream().filter(section -> !section.isDeleted()).toList();
    }

    @GetMapping("/{id}")
    public CurriculumCourseSection byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumCourseSection create(@RequestBody CreateCurriculumCourseSection command) {
        CurriculumCourseSection section = new CurriculumCourseSection();
        apply(section, command);
        return sectionRepository.save(section);
    }

    @PutMapping("/{id}")
    public CurriculumCourseSection update(@PathVariable long id, @RequestBody CreateCurriculumCourseSection command) {
        CurriculumCourseSection section = find(id);
        apply(section, command);
        return sectionRepository.save(section);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumCourseSection section = find(id);
        section.setDeleted(true);
        sectionRepository.save(section);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        sectionRepository.deleteById(id);
    }

    @GetMapping("/activate/{id}/{status}")
    public CurriculumCourseSection activate(@PathVariable long id, @PathVariable boolean status) {
        CurriculumCourseSection section = find(id);
        section.setActive(!status);
        return sectionRepository.save(section);
    }

    private CurriculumCourseSection find(long id) {
        return sectionRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Section " + id + " does not exist"));
    }

    private void apply(CurriculumCourseSection section, CreateCurriculumCourseSection command) {
        if (command.getTitle() == null || command.getTitle().isBlank()) {
            throw new InvalidRequestException("Section title should be provided");
        }
        if (command.getCurriculumProgram() == null) {
            throw new InvalidRequestException("Curriculum programme should be provided");
        }
        CurriculumProgram program = programRepository.findById(command.getCurriculumProgram())
                .orElseThrow(() -> new InvalidRequestException("Program " + command.getCurriculumProgram() + " does not exist"));

        section.setTitle(command.getTitle());
        section.setCode(command.getCode());
        section.setCurriculumProgram(program);

        if (command.getCurriculumOutcome() != null) {
            CurriculumOutcome outcome = outcomeRepository.findById(command.getCurriculumOutcome())
                    .orElseThrow(() -> new InvalidRequestException("Outcome " + command.getCurriculumOutcome() + " does not exist"));
            section.setCurriculumOutcome(outcome);
        } else {
            section.setCurriculumOutcome(null);
        }

        if (command.getEmployee() != null) {
            List<HumanResourceEmployee> employees = command.getEmployee().isEmpty()
                    ? List.of()
                    : employeeRepository.findAllByIdIn(command.getEmployee());
            section.setEmployee(employees);
        } else if (section.getEmployee() == null) {
            section.setEmployee(List.of());
        }
    }
}
