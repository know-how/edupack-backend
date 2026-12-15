package com.edupack.curriculummanagement.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumClass;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Repositories.CurriculumClassRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/classes")
@RequiredArgsConstructor
public class CurriculumApiClassController {

    private final CurriculumClassRepository classRepository;
    private final CurriculumCourseRepository courseRepository;

    @GetMapping
    public Page<CurriculumClass> page(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(defaultValue = "") String searchQuery,
                                      @RequestParam(defaultValue = "id,asc") String[] sort) {
        return classRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumClass> all() {
        return classRepository.findAllByDeletedIsFalseOrderByNameAsc();
    }

    @GetMapping("/{id}")
    public CurriculumClass byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumClass create(@RequestBody ClassCommand command) {
        CurriculumClass curriculumClass = new CurriculumClass();
        apply(curriculumClass, command);
        return classRepository.save(curriculumClass);
    }

    @PutMapping("/{id}")
    public CurriculumClass update(@PathVariable long id, @RequestBody ClassCommand command) {
        CurriculumClass curriculumClass = find(id);
        apply(curriculumClass, command);
        return classRepository.save(curriculumClass);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumClass curriculumClass = find(id);
        curriculumClass.setDeleted(true);
        classRepository.save(curriculumClass);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        classRepository.deleteById(id);
    }

    @GetMapping("/activate/{id}/{status}")
    public CurriculumClass activate(@PathVariable long id, @PathVariable boolean status) {
        CurriculumClass curriculumClass = find(id);
        curriculumClass.setActive(!status);
        return classRepository.save(curriculumClass);
    }

    private CurriculumClass find(long id) {
        return classRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Class " + id + " does not exist"));
    }

    private void apply(CurriculumClass curriculumClass, ClassCommand command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Class name should be provided");
        }
        if (command.getCourseId() == null) {
            throw new InvalidRequestException("Course should be provided");
        }
        CurriculumCourse course = courseRepository.findById(command.getCourseId())
                .orElseThrow(() -> new InvalidRequestException("Course " + command.getCourseId() + " does not exist"));

        curriculumClass.setName(command.getName());
        curriculumClass.setCourse(course);
        curriculumClass.setAcademicYearId(command.getAcademicYearId());
        curriculumClass.setSemesterId(command.getSemesterId());
        curriculumClass.setInstructorId(command.getInstructorId());
        curriculumClass.setCapacity(command.getCapacity());
    }

    @Data
    public static class ClassCommand {
        private String name;
        private Long courseId;
        private Long academicYearId;
        private Long semesterId;
        private Long instructorId;
        private Integer capacity;
    }
}
