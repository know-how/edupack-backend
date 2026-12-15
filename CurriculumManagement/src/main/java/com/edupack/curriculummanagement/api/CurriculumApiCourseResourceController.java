package com.edupack.curriculummanagement.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Models.CurriculumCourseResource;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseResourceRepository;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseResource;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/courses/resources")
@RequiredArgsConstructor
public class CurriculumApiCourseResourceController {

    private final CurriculumCourseResourceRepository resourceRepository;
    private final CurriculumCourseRepository courseRepository;

    @GetMapping
    public Page<CurriculumCourseResource> page(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(defaultValue = "") String searchQuery,
                                               @RequestParam(defaultValue = "id,asc") String[] sort) {
        return resourceRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumCourseResource> all() {
        return resourceRepository.findAll().stream().filter(resource -> !resource.isDeleted()).toList();
    }

    @GetMapping("/by-course/{courseId}")
    public List<CurriculumCourseResource> byCourse(@PathVariable long courseId) {
        return resourceRepository.findAllByCurriculumCourse_IdAndDeletedIsFalseOrderByNameAsc(courseId);
    }

    @GetMapping("/{id}")
    public CurriculumCourseResource byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumCourseResource create(@RequestBody CreateCurriculumCourseResource command) {
        CurriculumCourseResource resource = new CurriculumCourseResource();
        apply(resource, command);
        return resourceRepository.save(resource);
    }

    @PutMapping("/{id}")
    public CurriculumCourseResource update(@PathVariable long id, @RequestBody CreateCurriculumCourseResource command) {
        CurriculumCourseResource resource = find(id);
        apply(resource, command);
        return resourceRepository.save(resource);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumCourseResource resource = find(id);
        resource.setDeleted(true);
        resourceRepository.save(resource);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        resourceRepository.deleteById(id);
    }

    private CurriculumCourseResource find(long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Resource " + id + " does not exist"));
    }

    private void apply(CurriculumCourseResource resource, CreateCurriculumCourseResource command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Resource name should be provided");
        }
        resource.setName(command.getName());
        resource.setCourseVideoLink(command.getCourseVideoLink());
        resource.setElibraryLink(command.getElibraryLink());

        if (command.getCurriculumCourseId() != null) {
            CurriculumCourse course = courseRepository.findById(command.getCurriculumCourseId())
                    .orElseThrow(() -> new InvalidRequestException("Course " + command.getCurriculumCourseId() + " does not exist"));
            resource.setCurriculumCourse(course);
        }
    }
}
