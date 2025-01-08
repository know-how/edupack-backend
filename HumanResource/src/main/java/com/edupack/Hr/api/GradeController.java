package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Hr.context.services.commands.CreateGrade;
import com.edupack.Hr.context.services.HumanResourceEmployeeGradeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

    @GetMapping("/get-by_id-grade/{gradeId}")
    @ApiOperation("Get grade by id")
    public HumanResourceEmployeeGrade getGrade(@PathVariable long gradeId) {
        return humanResourceEmployeeGradeService.findById(gradeId);
    }

    @DeleteMapping("/delete-grade/{gradeId}")
    @Operation(summary = "Delete grade")
    public HumanResourceEmployeeGrade delete(@PathVariable long gradeId) {
        humanResourceEmployeeGradeService.delete(gradeId);
        return null;
    }

    @DeleteMapping("/soft-delete-grade/{gradeId}")
    @Operation(summary = "Delete grade")
    public HumanResourceEmployeeGrade softDelete(@PathVariable long gradeId) {
        humanResourceEmployeeGradeService.pseudoDelete(gradeId);
        return null;
    }
}
 