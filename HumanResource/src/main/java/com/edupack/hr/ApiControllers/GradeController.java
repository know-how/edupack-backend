package com.edupack.hr.ApiControllers;

import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.models.HumanResourceEmployeeGrade;
import com.edupack.hr.context.services.Create.CreateGrade;
import com.edupack.hr.context.services.HumanResourceEmployeeGradeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 15/11/2022
 */
@RestController
@Api(tags="Hr grades management")
@RequestMapping("/v1/hr/employee")
public class GradeController {
    /* Created by knowhow on 15/11/2022 */

    private final HumanResourceEmployeeGradeService humanResourceEmployeeGradeService;

    public GradeController(HumanResourceEmployeeGradeService humanResourceEmployeeGradeService) {
        this.humanResourceEmployeeGradeService = humanResourceEmployeeGradeService;
    }

    @PostMapping("/grade/create")
    @ApiOperation("Create gardes")
    public HumanResourceEmployeeGrade createGrade(@RequestBody CreateGrade createGrade) {
        return humanResourceEmployeeGradeService.create(createGrade);
    }

    @PostMapping("/update-grade/{gradeId}")
    @ApiOperation("Update Grade")
    public HumanResourceEmployeeGrade updateGrade(@RequestBody CreateGrade updateGradeContext, @PathVariable long gradeId) {
        updateGradeContext.setId(gradeId);
        return humanResourceEmployeeGradeService.update(updateGradeContext);
    }

    @GetMapping("/all-grades")
    @ApiOperation("Get all grades")
    public Collection<HumanResourceEmployeeGrade> getAllGrades (){
        return humanResourceEmployeeGradeService.findAll();
    }

    @GetMapping("/get-by_id-grade/{gradeId}")
    @ApiOperation("Get grade by id")
    public HumanResourceEmployeeGrade getGrade(@PathVariable long gradeId) {
        return humanResourceEmployeeGradeService.findById(gradeId);
    }

    @DeleteMapping("/delete-grade/{gradeId}")
    @ApiOperation("Delete grade")
    public HumanResourceEmployeeGrade delete(@PathVariable long gradeId) {
        humanResourceEmployeeGradeService.delete(gradeId);
        return null;
    }

    @DeleteMapping("/soft-delete-grade/{gradeId}")
    @ApiOperation("Delete grade")
    public HumanResourceEmployeeGrade softDelete(@PathVariable long gradeId) {
        humanResourceEmployeeGradeService.pseudoDelete(gradeId);
        return null;
    }
}
 