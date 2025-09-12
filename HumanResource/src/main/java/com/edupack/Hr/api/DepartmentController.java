package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Hr.context.services.commands.CreateDepartment;
import com.edupack.Hr.context.services.HumanResourceDepartmentService;
import com.edupack.internalaudit.ListenersAnnotation.ListenForAction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 14/11/2022
 */
@RestController
@Tag(name = "Human Resource HR")
@RequestMapping("/v1/hr/")
public class DepartmentController {
    private final HumanResourceDepartmentService humanResourceDepartmentService;

    public DepartmentController(HumanResourceDepartmentService humanResourceDepartmentService) {
        this.humanResourceDepartmentService = humanResourceDepartmentService;
    }

    @PostMapping("/create-department")
    @Operation(summary = "Create Department")
    @ListenForAction(module = "Human Resource", action = "Creating Department")
    public HumanResourceDepartment createDepartment(@RequestBody CreateDepartment createDepartment) {
        return humanResourceDepartmentService.create(createDepartment);
    }

    @PutMapping("/update-department/{departmentId}")
    @Operation(summary = "Update Department")
    @ListenForAction(module = "Human Resource Management", action = "Update Department")
    public HumanResourceDepartment updateDepartment(@RequestBody CreateDepartment updateDepartmentContext, @PathVariable long departmentId) {
        updateDepartmentContext.setId(departmentId);
        return humanResourceDepartmentService.update(updateDepartmentContext);
    }

    @GetMapping("/all-departments")
    @Operation(summary = "Get all departments")
    @ListenForAction( module = "Human Resource Management", action = "Get All Departments")
    public Collection<HumanResourceDepartment> getAllDepartments() {
        return humanResourceDepartmentService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-departments-pageable")
    @Operation(summary = "Get All Departments Pageable")
    public Page<HumanResourceDepartment> getAllPageableDepartments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return humanResourceDepartmentService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Department")
    @GetMapping("/activate-department/{departmentId}/{status}")
    public HumanResourceDepartment activateDepartment(
            @PathVariable("departmentId") Long departmentId,
            @PathVariable("status") boolean status) {
        return humanResourceDepartmentService.activateOrDeactivate(departmentId, status);
    }

    @GetMapping("/get-department-by-id/{departmentId}")
    @Operation(summary = "Get department by id")
    public HumanResourceDepartment getDepartment(@PathVariable long departmentId) {
        return humanResourceDepartmentService.findById(departmentId);
    }

    @DeleteMapping("/delete-department/{departmentId}")
    @Operation(summary = "Permanently Delete department")
    public void delete(@PathVariable long departmentId) {
        humanResourceDepartmentService.delete(departmentId);
    }

    @DeleteMapping("/soft-delete-department/{departmentId}")
    @Operation(summary = "Soft Delete department")
    public void softDelete(@PathVariable long departmentId) {
        humanResourceDepartmentService.pseudoDelete(departmentId);
    }

}