package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.services.AdmissionProgramService;
import com.edupack.admission.services.commands.CreateAdmissionProgram;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.admission.api
 * @DATE : 01/17/2025
 */

@RestController
@Tag(name = "Admission")
@RequestMapping("/v1/admission")
public class AdmissionProgramController {
    private final AdmissionProgramService admissionProgramService;

    public AdmissionProgramController(AdmissionProgramService admissionProgramService) {
        this.admissionProgramService = admissionProgramService;
    }


    @PostMapping("/admission-create-program")
    @Operation(summary="Create  program")
    public AdmissionProgram create(@RequestBody CreateAdmissionProgram createAdmissionProgram) {
        return admissionProgramService.create(createAdmissionProgram);
    }

    @GetMapping("/all-admission-program")
    @Operation(summary="Get all  programs")
    public Collection<AdmissionProgram> getAllPrograms() {
        return admissionProgramService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/admission-update-program/{programId}")
    @Operation(summary="Update  program")
    public AdmissionProgram update(@RequestBody CreateAdmissionProgram createAdmissionProgram, @PathVariable long programId) {
        createAdmissionProgram.setId(programId);
        return admissionProgramService.update(createAdmissionProgram);
    }

    @Operation(summary = "Activate/Deactivate Program")
    @GetMapping("/activate-program/{programId}/{status}")
    public AdmissionProgram activateProgram(
            @PathVariable("programId") Long programId,
            @PathVariable("status") boolean status) {
        return admissionProgramService.activateOrDeactivate(programId, status);
    }

    @GetMapping("/get-program-by-id/{programId}")
    @Operation(summary = "Get program by id")
    public AdmissionProgram getProgramById(@PathVariable long programId) {
        return admissionProgramService.findById(programId);
    }

    @DeleteMapping("/delete-program/{programId}")
    @Operation(summary = "Permanently Delete program")
    public AdmissionProgram delete(@PathVariable long programId) {
        admissionProgramService.delete(programId);
        return null;
    }

    @DeleteMapping("/soft-delete-program/{programId}")
    @Operation(summary = "Delete program")
    public AdmissionProgram softDelete(@PathVariable long programId) {
        admissionProgramService.pseudoDelete(programId);
        return null;
    }
}
