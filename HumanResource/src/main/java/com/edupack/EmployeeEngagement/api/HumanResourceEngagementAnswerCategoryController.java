package com.edupack.EmployeeEngagement.api;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementAnswerCategory;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementAnswerCategoryService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementAnswerCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.api
 * @DATE : 09/22/2025-12:02
 */
@RestController
@Tag(name = "Human Resource Engagement And Satisfaction")
@RequestMapping("/v1/hr/engagement-and-satisfaction")
@AllArgsConstructor
public class HumanResourceEngagementAnswerCategoryController {
    private final HumanResourceEngagementAnswerCategoryService humanResourceEngagementAnswerCategoryService;

    @PostMapping("/create-answer-category")
    @Operation(summary = "Create Answer Category")
    public HumanResourceEngagementAnswerCategory createEngagementAnswerCategory(@RequestBody CreateHumanResourceEngagementAnswerCategory createEngagementAnswerCategory) {
        return humanResourceEngagementAnswerCategoryService.create(createEngagementAnswerCategory);
    }

    @PutMapping("/update-answer-category/{answerCategoryId}")
    @Operation(summary = "Update Answer Category")
    public HumanResourceEngagementAnswerCategory updateEngagementAnswerCategory(@RequestBody CreateHumanResourceEngagementAnswerCategory updateEngagementAnswerCategoryContext, @PathVariable Long answerCategoryId) {
        updateEngagementAnswerCategoryContext.setId(answerCategoryId);
        return  humanResourceEngagementAnswerCategoryService.update(updateEngagementAnswerCategoryContext);
    }
    @GetMapping("/all-answer-category")
    @Operation(summary = "Get All Answer Category")
    public Collection<HumanResourceEngagementAnswerCategory> getAllEngagementAnswerCategory() {
        return humanResourceEngagementAnswerCategoryService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-answer-categories-pageable")
    @Operation(summary = "Get All Pay Periods Pageable")
    public Page<HumanResourceEngagementAnswerCategory> getAllPageableTypes(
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
        return  humanResourceEngagementAnswerCategoryService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-answer-category-by-id/{answerCategoryId}")
    @Operation(summary = "Get Answer Category by id")
    public HumanResourceEngagementAnswerCategory getEngagementAnswerCategory(@PathVariable Long answerCategoryId) {
        return humanResourceEngagementAnswerCategoryService.findById(answerCategoryId);
    }

    @Operation(summary = "Activate/Deactivate Answer Category")
    @GetMapping("/activate-answer-category/{answerCategoryId}/{status}")
    public HumanResourceEngagementAnswerCategory activatePayPeriod(
            @PathVariable("answerCategoryId") Long answerCategoryId,
            @PathVariable("status") boolean status) {
        return humanResourceEngagementAnswerCategoryService.activateOrDeactivate(answerCategoryId, status);
    }


    @DeleteMapping("/soft-delete-answer-category/{answerCategoryId}")
    @Operation(summary= "Delete answer-category ")
    public void softDelete(@PathVariable long answerCategoryId) {
        humanResourceEngagementAnswerCategoryService.pseudoDelete(answerCategoryId);
    }

    @DeleteMapping("/delete-answer-category/{answerCategoryId}")
    @Operation(summary = "Delete answer-category by id")
    public void delete(@PathVariable Long answerCategoryId){
        humanResourceEngagementAnswerCategoryService.delete(answerCategoryId);
    }
}
