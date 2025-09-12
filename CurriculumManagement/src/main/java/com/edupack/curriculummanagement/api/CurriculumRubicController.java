package com.edupack.curriculummanagement.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.curriculummanagement.Models.CurriculumRubic;
import com.edupack.curriculummanagement.services.CurriculumRubicService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumRubic;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.api
 * @DATE : 01/19/2025
 */
@RestController
@Tag(name = "Curriculum")
@RequestMapping("/v1/curriculum")
public class CurriculumRubicController {
    private final CurriculumRubicService curriculumRubicService;

    public CurriculumRubicController(CurriculumRubicService curriculumRubicService) {
        this.curriculumRubicService = curriculumRubicService;
    }

    @PostMapping("/curriculum-create-rubic")
    @Operation(summary="Create  rubic")
    public CurriculumRubic create(@RequestBody CreateCurriculumRubic createCurriculumRubic) {
        return curriculumRubicService.create(createCurriculumRubic);
    }

    @GetMapping("/all-curriculum-rubic")
    @Operation(summary="Get all  rubics")
    public Collection<CurriculumRubic> getAllCurriculumRubics() {
        return curriculumRubicService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-curriculum-rubic-pageable")
    @Operation(summary = "Get All Curriculum Rubic Pageable")
    public Page<CurriculumRubic> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  curriculumRubicService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @PutMapping("/curriculum-update-rubic/{rubicId}")
    @Operation(summary="Update  rubic")
    public CurriculumRubic update(@RequestBody CreateCurriculumRubic createCurriculumRubic, @PathVariable long rubicId) {
        createCurriculumRubic.setId(rubicId);
        return curriculumRubicService.update(createCurriculumRubic);
    }

    @Operation(summary = "Activate/Deactivate Rubic")
    @GetMapping("/activate-rubic/{rubicId}/{status}")
    public CurriculumRubic activateCurriculumRubic(
            @PathVariable("rubicId") Long rubicId,
            @PathVariable("status") boolean status) {
        return curriculumRubicService.activateOrDeactivate(rubicId, status);
    }

    @GetMapping("/get-rubic-by-id/{rubicId}")
    @Operation(summary = "Get rubic by id")
    public CurriculumRubic getCurriculumRubicById(@PathVariable long rubicId) {
        return curriculumRubicService.findById(rubicId);
    }

    @DeleteMapping("/delete-rubic/{rubicId}")
    @Operation(summary = "Permanently Delete rubic")
    public void delete(@PathVariable long rubicId) {
        curriculumRubicService.delete(rubicId);
    }

    @DeleteMapping("/soft-delete-rubic/{rubicId}")
    @Operation(summary = "Delete rubic")
    public void softDelete(@PathVariable long rubicId) {
        curriculumRubicService.pseudoDelete(rubicId);
    }
}
