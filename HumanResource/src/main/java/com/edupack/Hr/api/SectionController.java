package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.Hr.context.services.commands.CreateSection;
import com.edupack.Hr.context.services.HumanResourceSectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.EntityListeners;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 18/2/2023
 */
@RestController
@RequestMapping("/v1/hr")
@Tag(name = "Human Resource HR")
@EntityListeners(AuditingEntityListener.class)
public class SectionController {
    private final HumanResourceSectionService humanResourceSectionService;

    public SectionController(HumanResourceSectionService humanResourceSectionService) {
        this.humanResourceSectionService = humanResourceSectionService;
    }

    @PostMapping("/create-section")
    @Operation(summary = "Create Section")
    public HumanResourceSection createSection(@RequestBody CreateSection createSection) {
        return humanResourceSectionService.create(createSection);
    }

    @PutMapping("/update-section/{sectionId}")
    @Operation(summary = "Update Section")
    public HumanResourceSection updateSection(@RequestBody CreateSection updateSectionContext, @PathVariable long sectionId) {
        updateSectionContext.setId(sectionId);
        return humanResourceSectionService.update(updateSectionContext);
    }

    @GetMapping("/all-sections")
    @Operation(summary = "Get All Sections")
    public Collection<HumanResourceSection> getAllSections() {
        return humanResourceSectionService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-sections-pageable")
    @Operation(summary = "Get All Sections Pageable")
    public Page<HumanResourceSection> getAllSectionsPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return humanResourceSectionService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-by-id-section/{sectionId}")
    @Operation(summary = "Get Section by ID")
    public HumanResourceSection getSection(@PathVariable long sectionId) {
        return humanResourceSectionService.findById(sectionId);
    }

    @Operation(summary = "Activate/Deactivate Section")
    @GetMapping("/activate-section/{sectionId}/{status}")
    public HumanResourceSection activateSection(
            @PathVariable("sectionId") long sectionId,
            @PathVariable("status") boolean status) {
        return humanResourceSectionService.activateOrDeactivate(sectionId, status);
    }

    @GetMapping("/get-all-sections-by-sub-department-id/{subDepartmentId}")
    @Operation(summary = "Get All Sections in a Sub Department")
    public Collection<HumanResourceSection> getSectionsBySubDepartment(@PathVariable long subDepartmentId) {
        return humanResourceSectionService.findBySubDepartmentId(subDepartmentId);
    }

    @DeleteMapping("/soft-delete-section/{sectionId}")
    @Operation(summary = "Soft Delete Section")
    public void softDelete(@PathVariable long sectionId) {
        humanResourceSectionService.pseudoDelete(sectionId);
    }

    @DeleteMapping("/delete-section/{sectionId}")
    @Operation(summary = "Permanently Delete Section")
    public void delete(@PathVariable long sectionId) {
        humanResourceSectionService.delete(sectionId);
    }
}