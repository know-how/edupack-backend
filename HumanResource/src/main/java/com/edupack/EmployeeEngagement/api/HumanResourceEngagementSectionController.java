package com.edupack.EmployeeEngagement.api;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSection;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementSectionService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementSection;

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
 * @DATE : 09/22/2025-12:28
 */
@RestController
@Tag(name = "Human Resource Engagement And Satisfaction")
@RequestMapping("/v1/hr/engagement-and-satisfaction")
@AllArgsConstructor
public class HumanResourceEngagementSectionController {
    private final HumanResourceEngagementSectionService humanResourceEngagementSectionService;

    @PostMapping("/create-engagement-section")
    @Operation(summary = "Create Engagement Section")
    public HumanResourceEngagementSection createHumanResourceEngagementSection(@RequestBody CreateHumanResourceEngagementSection createHumanResourceEngagementSection) {
        return humanResourceEngagementSectionService.create(createHumanResourceEngagementSection);
    }

    @PutMapping("/update-engagement-section/{sectionId}")
    @Operation(summary = "Update Engagement Section")
    public HumanResourceEngagementSection updateEngagementAnswerCategory(@RequestBody CreateHumanResourceEngagementSection updateEngagementSection, @PathVariable Long sectionId) {
        updateEngagementSection.setId(sectionId);
        return  humanResourceEngagementSectionService.update(updateEngagementSection);
    }
    @GetMapping("/all-engagement-section")
    @Operation(summary = "Get All Engagement Section")
    public Collection<HumanResourceEngagementSection> getAllEngagementAnswerCategory() {
        return humanResourceEngagementSectionService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-engagement-section-pageable")
    @Operation(summary = "Get All Pay Periods Pageable")
    public Page<HumanResourceEngagementSection> getAllPageableTypes(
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
        return  humanResourceEngagementSectionService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-engagement-section-by-id/{sectionId}")
    @Operation(summary = "Get Engagement Section by id")
    public HumanResourceEngagementSection getEngagementAnswerCategory(@PathVariable Long sectionId) {
        return humanResourceEngagementSectionService.findById(sectionId);
    }

    @Operation(summary = "Activate/Deactivate Engagement Section")
    @GetMapping("/activate-engagement-section/{sectionId}/{status}")
    public HumanResourceEngagementSection activatePayPeriod(
            @PathVariable("sectionId") Long sectionId,
            @PathVariable("status") boolean status) {
        return humanResourceEngagementSectionService.activateOrDeactivate(sectionId, status);
    }


    @DeleteMapping("/soft-delete-engagement-section/{sectionId}")
    @Operation(summary = "Delete engagement-section ")
    public void softDelete(@PathVariable long sectionId) {
        humanResourceEngagementSectionService.pseudoDelete(sectionId);
    }

    @DeleteMapping("/delete-engagement-section/{sectionId}")
    @Operation(summary = "Delete engagement-section by id")
    public void delete(@PathVariable Long sectionId){
        humanResourceEngagementSectionService.delete(sectionId);
    }
}
