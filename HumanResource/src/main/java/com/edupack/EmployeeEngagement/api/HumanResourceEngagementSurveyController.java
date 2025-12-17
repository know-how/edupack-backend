package com.edupack.EmployeeEngagement.api;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSurvey;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementSurveyService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementSurvey;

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
 * @DATE : 09/22/2025-14:16
 */
@RestController
@Tag(name = "Human Resource Engagement And Satisfaction")
@RequestMapping("/v1/hr/engagement-and-satisfaction")
@AllArgsConstructor
public class HumanResourceEngagementSurveyController {
    private final HumanResourceEngagementSurveyService humanResourceEngagementSurveyService;

    @PostMapping("/create-survey")
    @Operation(summary = "Create Question")
    public HumanResourceEngagementSurvey createEngagementSurvey(@RequestBody CreateHumanResourceEngagementSurvey createEngagementSurvey) {
        return humanResourceEngagementSurveyService.create(createEngagementSurvey);
    }

    @PutMapping("/update-survey/{surveyId}")
    @Operation(summary = "Update Survey")
    public HumanResourceEngagementSurvey updateEngagementQuestion(@RequestBody CreateHumanResourceEngagementSurvey updateEngagementSurveyContext, @PathVariable Long surveyId) {
        updateEngagementSurveyContext.setId(surveyId);
        return  humanResourceEngagementSurveyService.update(updateEngagementSurveyContext);
    }
    @GetMapping("/all-survey")
    @Operation(summary = "Get All Survey")
    public Collection<HumanResourceEngagementSurvey> getAllEngagementQuestion() {
        return humanResourceEngagementSurveyService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-surveys-pageable")
    @Operation(summary = "Get All Pay Periods Pageable")
    public Page<HumanResourceEngagementSurvey> getAllPageableTypes(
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
        return  humanResourceEngagementSurveyService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-survey-by-id/{surveyId}")
    @Operation(summary = "Get Survey by id")
    public HumanResourceEngagementSurvey getEngagementQuestion(@PathVariable Long surveyId) {
        return humanResourceEngagementSurveyService.findById(surveyId);
    }

    @Operation(summary = "Activate/Deactivate Survey")
    @GetMapping("/activate-survey/{surveyId}/{status}")
    public HumanResourceEngagementSurvey activatePayPeriod(
            @PathVariable("surveyId") Long surveyId,
            @PathVariable("status") boolean status) {
        return humanResourceEngagementSurveyService.activateOrDeactivate(surveyId, status);
    }


    @DeleteMapping("/soft-delete-payroll/{surveyId}")
    @Operation(summary = " Delete survey")
    public void softDelete(@PathVariable long surveyId) {
        humanResourceEngagementSurveyService.pseudoDelete(surveyId);
    }

    @DeleteMapping("/delete-survey/{surveyId}")
    @Operation(summary = "Delete survey by id")
    public void delete(@PathVariable Long surveyId){
        humanResourceEngagementSurveyService.delete(surveyId);
    }
}
