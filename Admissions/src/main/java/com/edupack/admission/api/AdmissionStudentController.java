package com.edupack.admission.api;

import com.edupack.admission.services.AdmissionStudentNextOfKeenService;
import com.edupack.admission.services.AdmissionStudentService;
import com.edupack.admission.services.commands.CreateStudentCommand;
import com.edupack.admission.services.commands.CreateStudentNextOfKeen;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.AdmissionStudentNextOfKeen;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@Api(tags = "Admission Student Management")
@RequestMapping("/v1/admission-student-management")
public class AdmissionStudentController {
    /* Created by knowhow on 9/11/2022 */

    private final AdmissionStudentService admissionStudentService;
    private final AdmissionStudentNextOfKeenService admissionStudentNextOfKeenService;

    public AdmissionStudentController(AdmissionStudentService admissionStudentService,
                                      AdmissionStudentNextOfKeenService admissionStudentNextOfKeenService) {

        this.admissionStudentService = admissionStudentService;
        this.admissionStudentNextOfKeenService = admissionStudentNextOfKeenService;
    }

    @GetMapping("/v1/admission-student")
    @ApiOperation("Get Admission  students sort by lastname")
    public Page<AdmissionStudent> getAll(@PageableDefault(sort = "last_name") Pageable pageable,
                                         @RequestParam(required = false) String search) {
        return admissionStudentService.findAll(pageable, search);
    }

    @GetMapping("/v1/admission-stage/all")
    @ApiOperation("Get All  students")
    public Collection<AdmissionStudent> getAll() {
        return admissionStudentService.findAll();
    }

    @PostMapping("/v1/admissition-student-apply")
    @ApiOperation("Create  admission student Account application")
    public AdmissionStudent create(@RequestBody CreateStudentCommand createStudentContext) {
        return admissionStudentService.create(createStudentContext);
    }

    @PutMapping("/v1/admission-update-student/{studentId}")
    @ApiOperation("Update  student Account")
    public AdmissionStudent update(@RequestBody CreateStudentCommand updateAdmissionStudentContext, @PathVariable long studentId) {
        updateAdmissionStudentContext.setId(studentId);
        return admissionStudentService.update(updateAdmissionStudentContext);
    }

    @GetMapping("/v1/admission-student-byId/{studentId}")
    @ApiOperation("Get a student by Id")
    public AdmissionStudent getStudent(@PathVariable long studentId) {
        return admissionStudentService.findById(studentId);
    }

//    Next of keen
    @PostMapping("/v1/admissition-create-student-next-of-keen")
    @ApiOperation("Create student Next of keen")
    public AdmissionStudentNextOfKeen createStudentNextOfKeen(@RequestBody CreateStudentNextOfKeen createStudentNextOfKeen) {
        return admissionStudentNextOfKeenService.create(createStudentNextOfKeen);
    }

    @PutMapping("/v1/admission-update-student-next-of-keen/{studentId}/{nextOfKeenId}")
    @ApiOperation("Update  student Account")
    public AdmissionStudentNextOfKeen update(@RequestBody CreateStudentNextOfKeen updateAdmissionStudentNextOfKeenContext,
                                             @PathVariable long studentId,
                                             @PathVariable long nextOfKeenId) {
        updateAdmissionStudentNextOfKeenContext.setId(nextOfKeenId);
        return admissionStudentNextOfKeenService.update(updateAdmissionStudentNextOfKeenContext);
    }

    @PutMapping("/v1/admission-remove-student-next-of-keen/{nextOfKeenId}")
    @ApiOperation("Update  student Account")
    public void removeNextOfKeen(@PathVariable long nextOfKeenId) {
        admissionStudentNextOfKeenService.delete(nextOfKeenId);
    }
}
 