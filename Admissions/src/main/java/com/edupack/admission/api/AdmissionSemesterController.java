package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.services.commands.CreateSemester;
import com.edupack.admission.services.AdmissionSemesterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@Api(tags = "Admission semester Management")
@RequestMapping("/v1/admission-semester-management")
public class AdmissionSemesterController {
    /* Created by knowhow on 12/11/2022 */
    private final AdmissionSemesterService admissionSemesterService;
    public AdmissionSemesterController(AdmissionSemesterService admissionSemesterService) {

        this.admissionSemesterService = admissionSemesterService;
    }

    @PostMapping("/v1/admission-create-semester")
    @ApiOperation("Create  semester")
    public AdmissionSemester create(@RequestBody CreateSemester createSemester) {
        return admissionSemesterService.create(createSemester);
    }

    @GetMapping("/v1/admission-semester/all")
    @ApiOperation("Get all  semesters")
    public List<AdmissionSemester> getAll() {
        return (List<AdmissionSemester>) admissionSemesterService.findAll();
    }

    @PostMapping("/v1/admission-update-semester/{semesterId}")
    @ApiOperation("Update  semester")
    public AdmissionSemester update(@RequestBody CreateSemester updateSemester,@PathVariable long semesterId) {
        updateSemester.setId(semesterId);
        return admissionSemesterService.update(updateSemester);
    }
}
 