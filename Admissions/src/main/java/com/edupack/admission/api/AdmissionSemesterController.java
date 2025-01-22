package com.edupack.admission.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.services.commands.CreateSemester;
import com.edupack.admission.services.AdmissionSemesterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 12/11/2022
 */
@RestController
@Tag(name = "Admission")
@RequestMapping("/v1/admission")
public class AdmissionSemesterController {
    /* Created by knowhow on 12/11/2022 */
    private final AdmissionSemesterService admissionSemesterService;
    public AdmissionSemesterController(AdmissionSemesterService admissionSemesterService) {

        this.admissionSemesterService = admissionSemesterService;
    }

    @PostMapping("/admission-create-semester")
    @Operation(summary="Create  semester")
    public AdmissionSemester create(@RequestBody CreateSemester createSemester) {
        System.out.println(createSemester);
        return admissionSemesterService.create(createSemester);
    }

    @GetMapping("/all-admission-semester")
    @Operation(summary="Get all  semesters")
    public Collection<AdmissionSemester> getAllSemesters() {
        return admissionSemesterService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/admission-update-semester/{semesterId}")
    @Operation(summary="Update  semester")
    public AdmissionSemester update(@RequestBody CreateSemester updateSemester,@PathVariable long semesterId) {
        updateSemester.setId(semesterId);
        return admissionSemesterService.update(updateSemester);
    }

    @Operation(summary = "Activate/Deactivate Semester")
    @GetMapping("/activate-semester/{semesterId}/{status}")
    public AdmissionSemester activateSemester(
            @PathVariable("semesterId") Long semesterId,
            @PathVariable("status") boolean status) {
        return admissionSemesterService.activateOrDeactivate(semesterId, status);
    }

    @GetMapping("/get-semester-by-id/{semesterId}")
    @Operation(summary = "Get semester by id")
    public AdmissionSemester getSemesterById(@PathVariable long semesterId) {
        return admissionSemesterService.findById(semesterId);
    }

    @DeleteMapping("/delete-semester/{semesterId}")
    @Operation(summary = "Permanently Delete semester")
    public AdmissionSemester delete(@PathVariable long semesterId) {
        admissionSemesterService.delete(semesterId);
        return null;
    }

    @DeleteMapping("/soft-delete-semester/{semesterId}")
    @Operation(summary = "Delete semester")
    public AdmissionSemester softDelete(@PathVariable long semesterId) {
        admissionSemesterService.pseudoDelete(semesterId);
        return null;
    }
}
 