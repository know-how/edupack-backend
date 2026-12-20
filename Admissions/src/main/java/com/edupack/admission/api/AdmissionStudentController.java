package com.edupack.admission.api;

import com.edupack.admission.services.AdmissionStudentNextOfKeenService;
import com.edupack.admission.services.AdmissionStudentService;
import com.edupack.admission.services.commands.CreateStudentCommand;
import com.edupack.admission.services.commands.CreateStudentNextOfKeen;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.AdmissionStudentNextOfKeen;
import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.commons.exceptions.InvalidRequestException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.com.edupack.settings.Controllers
 * @Date 9/11/2022
 */
@RestController
@Tag(name = "Admission")
@RequestMapping("/v1/admission")
public class AdmissionStudentController {
    /* Created by knowhow on 9/11/2022 */

    private final AdmissionStudentService admissionStudentService;
    private final AdmissionStudentNextOfKeenService admissionStudentNextOfKeenService;

    public AdmissionStudentController(AdmissionStudentService admissionStudentService,
                                      AdmissionStudentNextOfKeenService admissionStudentNextOfKeenService) {

        this.admissionStudentService = admissionStudentService;
        this.admissionStudentNextOfKeenService = admissionStudentNextOfKeenService;
    }

    @GetMapping("/admission-student")
    @Operation(summary = "Get Admission students sorted by lastname, optionally filtered by application status")
    public Page<AdmissionStudent> getAll(@PageableDefault(sort = "last_name") Pageable pageable,
                                         @RequestParam(required = false) String search,
                                         @RequestParam(required = false) String applicationStatus) {
        if (applicationStatus != null && !applicationStatus.isBlank()) {
            ApplictionProgress status = null;
            for (ApplictionProgress candidate : ApplictionProgress.values()) {
                if (candidate.name().equalsIgnoreCase(applicationStatus.trim())) {
                    status = candidate;
                    break;
                }
            }
            if (status == null) {
                throw new InvalidRequestException("Unknown application status: " + applicationStatus);
            }
            return admissionStudentService.findByApplicationStatus(status, pageable, search);
        }
        return admissionStudentService.findAllAndDeletedIsFalse(pageable, search);
    }

//    @GetMapping("/admission-stage/all")
//    @Operation(summary = "Get All  students")
//    public Collection<AdmissionStudent> getAll() {
//        return admissionStudentService.findAll();
//    }

    @PostMapping("/admissition-student-apply")
    @Operation(summary = "Create  admission student Account application")
    public AdmissionStudent create(@RequestBody CreateStudentCommand createStudentContext) {
        return admissionStudentService.create(createStudentContext);
    }

    @PutMapping("/admission-update-student/{studentId}")
    @Operation(summary = "Update  student Account")
    public AdmissionStudent update(@RequestBody CreateStudentCommand updateAdmissionStudentContext, @PathVariable long studentId) {
        updateAdmissionStudentContext.setId(studentId);
        return admissionStudentService.update(updateAdmissionStudentContext);
    }

    @GetMapping("/vadmission-student-byId/{studentId}")
    @Operation(summary = "Get a student by Id")
    public AdmissionStudent getStudent(@PathVariable long studentId) {
        return admissionStudentService.findById(studentId);
    }

//    Next of keen
    @PostMapping("/admissition-create-student-next-of-keen")
    @Operation(summary = "Create student Next of keen")
    public AdmissionStudentNextOfKeen createStudentNextOfKeen(@RequestBody CreateStudentNextOfKeen createStudentNextOfKeen) {
        return admissionStudentNextOfKeenService.create(createStudentNextOfKeen);
    }

    @PutMapping("/admission-update-student-next-of-keen/{studentId}/{nextOfKeenId}")
    @Operation(summary = "Update  student Account")
    public AdmissionStudentNextOfKeen update(@RequestBody CreateStudentNextOfKeen updateAdmissionStudentNextOfKeenContext,
                                             @PathVariable long studentId,
                                             @PathVariable long nextOfKeenId) {
        updateAdmissionStudentNextOfKeenContext.setId(nextOfKeenId);
        return admissionStudentNextOfKeenService.update(updateAdmissionStudentNextOfKeenContext);
    }

    @PutMapping("/admission-remove-student-next-of-keen/{nextOfKeenId}")
    @Operation(summary = "Update  student Account")
    public void removeNextOfKeen(@PathVariable long nextOfKeenId) {
        admissionStudentNextOfKeenService.delete(nextOfKeenId);
    }
}
 