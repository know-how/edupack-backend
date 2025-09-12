package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Hr.context.services.commands.CreateGrade;
import com.edupack.Hr.context.services.HumanResourceEmployeeGradeService;
import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
 * @Date 15/11/2022
 */
@RestController
@Tag(name = "Human Resource HR")
@RequestMapping("/v1/hr")
public class GradeController {
    /* Created by knowhow on 15/11/2022 */

    private final HumanResourceEmployeeGradeService humanResourceEmployeeGradeService;

    public GradeController(HumanResourceEmployeeGradeService humanResourceEmployeeGradeService) {
        this.humanResourceEmployeeGradeService = humanResourceEmployeeGradeService;
    }

    @PostMapping("/create-grade")
    @ApiOperation("Create gardes")
    public HumanResourceEmployeeGrade createGrade(@RequestBody CreateGrade createGrade) {
        return humanResourceEmployeeGradeService.create(createGrade);
    }

    @PostMapping("/update-grade/{gradeId}")
    @Operation(summary = "Update Grade")
    public HumanResourceEmployeeGrade updateGrade(@RequestBody CreateGrade updateGradeContext, @PathVariable long gradeId) {
        updateGradeContext.setId(gradeId);
        return humanResourceEmployeeGradeService.update(updateGradeContext);
    }

    @Operation(summary = "Activate/Deactivate Grade")
    @GetMapping("/activate-garde/{gradeId}/{status}")
    public HumanResourceEmployeeGrade activateGrade(
            @PathVariable("gradeId") Long gradeId,
            @PathVariable("status") boolean status) {
        return humanResourceEmployeeGradeService.activateOrDeactivate(gradeId, status);
    }

    @GetMapping("/all-grades")
    @Operation(summary = "Get all grades")
    public Collection<HumanResourceEmployeeGrade> getAllGrades (){
        return humanResourceEmployeeGradeService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-grades-pageable")
    @Operation(summary = "Get All Grades Pageable")
    public Page<HumanResourceEmployeeGrade> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  humanResourceEmployeeGradeService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-by_id-grade/{gradeId}")
    @ApiOperation("Get grade by id")
    public HumanResourceEmployeeGrade getGrade(@PathVariable long gradeId) {
        return humanResourceEmployeeGradeService.findById(gradeId);
    }

    @DeleteMapping("/delete-grade/{gradeId}")
    @Operation(summary = "Delete grade")
    public void delete(@PathVariable long gradeId) {
        humanResourceEmployeeGradeService.delete(gradeId);
    }

    @DeleteMapping("/soft-delete-grade/{gradeId}")
    @Operation(summary = "Delete grade")
    public void softDelete(@PathVariable long gradeId) {
        humanResourceEmployeeGradeService.pseudoDelete(gradeId);
    }
}
 