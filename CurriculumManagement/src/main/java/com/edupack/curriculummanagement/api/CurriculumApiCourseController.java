package com.edupack.curriculummanagement.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/courses")
@RequiredArgsConstructor
public class CurriculumApiCourseController {

    private final CurriculumCourseRepository courseRepository;
    private final CurriculumProgramRepository programRepository;
    private final CurriculumOutcomeRepository outcomeRepository;
    private final HumanResourceEmployeeRepository employeeRepository;

    @GetMapping
    public Page<CurriculumCourse> page(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(defaultValue = "") String searchQuery,
                                       @RequestParam(defaultValue = "id,asc") String[] sort) {
        return courseRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumCourse> all() {
        return courseRepository.findAll().stream().filter(course -> !course.isDeleted()).toList();
    }

    @GetMapping("/{id}")
    public CurriculumCourse byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumCourse create(@RequestBody CreateCurriculumCourse command) {
        CurriculumCourse course = new CurriculumCourse();
        apply(course, command);
        return courseRepository.save(course);
    }

    @PutMapping("/{id}")
    public CurriculumCourse update(@PathVariable long id, @RequestBody CreateCurriculumCourse command) {
        CurriculumCourse course = find(id);
        apply(course, command);
        return courseRepository.save(course);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumCourse course = find(id);
        course.setDeleted(true);
        courseRepository.save(course);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        courseRepository.deleteById(id);
    }

    @GetMapping("/activate/{id}/{status}")
    public CurriculumCourse activate(@PathVariable long id, @PathVariable boolean status) {
        CurriculumCourse course = find(id);
        course.setActive(!status);
        return courseRepository.save(course);
    }

    private CurriculumCourse find(long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Course " + id + " does not exist"));
    }

    private void apply(CurriculumCourse course, CreateCurriculumCourse command) {
        if (command.getTitle() == null || command.getTitle().isBlank()) {
            throw new InvalidRequestException("Course title should be provided");
        }
        if (command.getCurriculumProgram() == null) {
            throw new InvalidRequestException("Curriculum programme should be provided");
        }
        CurriculumProgram program = programRepository.findById(command.getCurriculumProgram())
                .orElseThrow(() -> new InvalidRequestException("Program " + command.getCurriculumProgram() + " does not exist"));

        course.setTitle(command.getTitle());
        course.setCode(command.getCode());
        course.setDescription(command.getDescription());
        course.setSyllabus(command.getSyllabus());
        course.setCurriculumProgram(program);

        if (command.getCurriculumOutcome() != null) {
            CurriculumOutcome outcome = outcomeRepository.findById(command.getCurriculumOutcome())
                    .orElseThrow(() -> new InvalidRequestException("Outcome " + command.getCurriculumOutcome() + " does not exist"));
            course.setCurriculumOutcome(outcome);
        } else {
            course.setCurriculumOutcome(null);
        }

        if (command.getInstructor() != null) {
            HumanResourceEmployee instructor = employeeRepository.findById(command.getInstructor())
                    .orElseThrow(() -> new InvalidRequestException("Instructor " + command.getInstructor() + " does not exist"));
            course.setInstructor(instructor);
        } else {
            course.setInstructor(null);
        }
    }
}
