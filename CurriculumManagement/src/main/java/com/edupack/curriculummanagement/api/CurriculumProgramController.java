package com.edupack.curriculummanagement.api;

import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.services.CurriculumProgramService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumProgram;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.api
 * @DATE : 01/18/2025
 */
@RestController
@Tag(name = "Curriculum")
@RequestMapping("/v1/curriculum")
public class CurriculumProgramController {
    private final CurriculumProgramService curriculumProgramService;

    public CurriculumProgramController(CurriculumProgramService curriculumProgramService) {
        this.curriculumProgramService = curriculumProgramService;
    }

    @PostMapping("/curriculum-create-program")
    @Operation(summary="Create  program")
    public CurriculumProgram create(@RequestBody CreateCurriculumProgram createCurriculumProgram) {
        return curriculumProgramService.create(createCurriculumProgram);
    }

    @GetMapping("/all-curriculum-program")
    @Operation(summary="Get all  programs")
    public Collection<CurriculumProgram> getAllCurriculumPrograms() {
        return curriculumProgramService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/curriculum-update-program/{programId}")
    @Operation(summary="Update  program")
    public CurriculumProgram update(@RequestBody CreateCurriculumProgram createCurriculumProgram, @PathVariable long programId) {
        createCurriculumProgram.setId(programId);
        return curriculumProgramService.update(createCurriculumProgram);
    }

    @Operation(summary = "Activate/Deactivate Program")
    @GetMapping("/activate-program/{programId}/{status}")
    public CurriculumProgram activateCurriculumProgram(
            @PathVariable("programId") Long programId,
            @PathVariable("status") boolean status) {
        return curriculumProgramService.activateOrDeactivate(programId, status);
    }

    @GetMapping("/get-program-by-id/{programId}")
    @Operation(summary = "Get program by id")
    public CurriculumProgram getCurriculumProgramById(@PathVariable long programId) {
        return curriculumProgramService.findById(programId);
    }

    @DeleteMapping("/delete-program/{programId}")
    @Operation(summary = "Permanently Delete program")
    public CurriculumProgram delete(@PathVariable long programId) {
        curriculumProgramService.delete(programId);
        return null;
    }

    @DeleteMapping("/soft-delete-program/{programId}")
    @Operation(summary = "Delete program")
    public CurriculumProgram softDelete(@PathVariable long programId) {
        curriculumProgramService.pseudoDelete(programId);
        return null;
    }
}
