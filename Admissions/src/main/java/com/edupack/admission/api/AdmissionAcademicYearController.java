package com.edupack.admission.api;

import com.edupack.admission.services.AdmissionAcademicYearService;
import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.services.commands.CreateAcademicYear;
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
@Api(tags = "Admission academic year Management")
@RequestMapping("/v1/admission-year-management")
public class AdmissionAcademicYearController {
    /* Created by knowhow on 12/11/2022 */
    private final AdmissionAcademicYearService admissionAcademicYearService;

    public AdmissionAcademicYearController(AdmissionAcademicYearService admissionAcademicYearService) {
        this.admissionAcademicYearService = admissionAcademicYearService;
    }

    @PostMapping("/v1/admission-create-academic-year")
    @ApiOperation("Create  academic year")
    public AdmissionAcademicYear create(@RequestBody CreateAcademicYear createAcademicYear) {
        return admissionAcademicYearService.create(createAcademicYear);
    }

    @GetMapping("/v1/admission-academic-year/all")
    @ApiOperation("Get all  academic year")
    public List<AdmissionAcademicYear> getAll() {
        return (List<AdmissionAcademicYear>) admissionAcademicYearService.findAll();
    }

    @PostMapping("/v1/admission-update-semester/{semesterId}")
    @ApiOperation("Update  academic year")
    public AdmissionAcademicYear update(@RequestBody CreateAcademicYear updateAcademicYear, @PathVariable long yearId) {
        updateAcademicYear.setId(yearId);
        return admissionAcademicYearService.update(updateAcademicYear);
    }
}
 