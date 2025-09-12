package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.services.commands.SubDepartmentCommand;
import com.edupack.Hr.context.services.HumanResourceDepartmentService;
import com.edupack.Hr.context.services.HumanResourceSubDepartmentService;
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
 * @Package com.edupack.settings.Controllers
 * @Date 8/11/2022
 */
@RestController
@RequestMapping("/v1/hr")
@Tag(name = "Human Resource HR")
@EntityListeners(AuditingEntityListener.class)
public class SubDepartmentController {
    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;
    private final HumanResourceDepartmentService humanResourceDepartmentService;

    public SubDepartmentController(
            HumanResourceSubDepartmentService humanResourceSubDepartmentService,
            HumanResourceDepartmentService humanResourceDepartmentService) {
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
        this.humanResourceDepartmentService = humanResourceDepartmentService;
    }

    @PostMapping("/create-sub-department")
    @Operation(summary = "Create Sub Department")
    public HumanResourceSubDepartment createSubDepartment(@RequestBody SubDepartmentCommand createSubDepartmentCommand) {
        return humanResourceSubDepartmentService.create(createSubDepartmentCommand);
    }

    @PutMapping("/update-sub-department/{subDepartmentId}")
    @Operation(summary = "Update Sub Department")
    public HumanResourceSubDepartment updateDepartment(@RequestBody SubDepartmentCommand updateDepartContext, @PathVariable long subDepartmentId) {
        updateDepartContext.setId(subDepartmentId);
        return humanResourceSubDepartmentService.update(updateDepartContext);
    }

    @GetMapping("/all-sub-department")
    @Operation(summary = "Get All Sub Departments")
    public Collection<HumanResourceSubDepartment> getAllSubDepartments() {
        return humanResourceSubDepartmentService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-sub-departments-pageable")
    @Operation(summary = "Get All Sub Departments Pageable")
    public Page<HumanResourceSubDepartment> getAllSubDepartmentsPageable(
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
        return humanResourceSubDepartmentService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-by-id-sub-department/{subDepartmentId}")
    @Operation(summary = "Get Sub Department by ID")
    public HumanResourceSubDepartment getDepartment(@PathVariable long subDepartmentId) {
        return humanResourceSubDepartmentService.findById(subDepartmentId);
    }

    @Operation(summary = "Activate/Deactivate Sub Department")
    @GetMapping("/activate-sub-department/{subDepartmentId}/{status}")
    public HumanResourceSubDepartment activateSubDepartment(
            @PathVariable("subDepartmentId") long subDepartmentId,
            @PathVariable("status") boolean status) {
        return humanResourceSubDepartmentService.activateOrDeactivate(subDepartmentId, status);
    }

    @GetMapping("/get-all-sub-departments-by-department-id/{departmentId}")
    @Operation(summary = "Get All Sub Departments in a Department")
    public Collection<HumanResourceSubDepartment> getSubDepartmentsByDepartment(@PathVariable long departmentId) {
        return humanResourceSubDepartmentService.getSubDepartmentsByDepartment(departmentId);
    }

    @DeleteMapping("/delete-sub-department/{subDepartmentId}")
    @Operation(summary = "Permanently Delete Sub Department")
    public void delete(@PathVariable long subDepartmentId) {
        humanResourceSubDepartmentService.delete(subDepartmentId);
    }

    @DeleteMapping("/soft-delete-sub-department/{subDepartmentId}")
    @Operation(summary = "Soft Delete Sub Department")
    public void softDelete(@PathVariable long subDepartmentId) {
        humanResourceSubDepartmentService.pseudoDelete(subDepartmentId);
    }
}