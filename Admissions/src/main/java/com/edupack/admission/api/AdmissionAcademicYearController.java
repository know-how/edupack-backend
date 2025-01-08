package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.services.AdmissionAcademicYearService;
import com.edupack.admission.services.commands.CreateAcademicYear;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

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
public class AdmissionAcademicYearController {
    /* Created by knowhow on 12/11/2022 */
    private final AdmissionAcademicYearService admissionAcademicYearService;

    public AdmissionAcademicYearController(AdmissionAcademicYearService admissionAcademicYearService) {
        this.admissionAcademicYearService = admissionAcademicYearService;
    }

    @PostMapping("/admission-create-academic-year")
    @Operation(summary ="Create  academic year")
    public AdmissionAcademicYear create(@RequestBody CreateAcademicYear createAcademicYear) {
        return admissionAcademicYearService.create(createAcademicYear);
    }

    @GetMapping("/admission-academic-year/all")
    @Operation(summary ="Get all academic year")
    public List<AdmissionAcademicYear> getAll() {
        return (List<AdmissionAcademicYear>) admissionAcademicYearService.findAll();
    }

    @PostMapping("/admission-update-academic-year/{yearId}")
    @Operation(summary ="Update  academic year")
    public AdmissionAcademicYear update(@RequestBody CreateAcademicYear updateAcademicYear, @PathVariable long yearId) {
        updateAcademicYear.setId(yearId);
        return admissionAcademicYearService.update(updateAcademicYear);
    }
}
 