package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.services.commands.CreateSemester;
import com.edupack.admission.services.AdmissionSemesterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
    @ApiOperation("Create  semester")
    public AdmissionSemester create(@RequestBody CreateSemester createSemester) {
        System.out.println(createSemester);
        return admissionSemesterService.create(createSemester);
    }

    @GetMapping("/admission-semester/all")
    @ApiOperation("Get all  semesters")
    public List<AdmissionSemester> getAll() {
        return (List<AdmissionSemester>) admissionSemesterService.findAll();
    }

    @PostMapping("/admission-update-semester/{semesterId}")
    @ApiOperation("Update  semester")
    public AdmissionSemester update(@RequestBody CreateSemester updateSemester,@PathVariable long semesterId) {
        updateSemester.setId(semesterId);
        return admissionSemesterService.update(updateSemester);
    }
}
 