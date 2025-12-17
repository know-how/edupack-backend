package com.edupack.EmployeeEngagement.api;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementQuestion;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementQuestionService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementBatchQuestionSaveDTO;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementQuestion;
import com.edupack.commons.DTO.BatchDeleteDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.api
 * @DATE : 09/22/2025-12:17
 */
@RestController
@Tag(name = "Human Resource Engagement And Satisfaction")
@RequestMapping("/v1/hr/engagement-and-satisfaction")
@AllArgsConstructor
public class HumanResourceEngagementQuestionController {
    private final HumanResourceEngagementQuestionService humanResourceEngagementQuestionService;

    /**
     * Creates a new engagement question.
     * @param createEngagementQuestion The command object containing the question details.
     * @return The newly created HumanResourceEngagementQuestion entity.
     */
    @PostMapping("/create-question")
    @Operation(summary = "Create Question")
    public HumanResourceEngagementQuestion createEngagementQuestion(@RequestBody CreateHumanResourceEngagementQuestion createEngagementQuestion) {
        return humanResourceEngagementQuestionService.create(createEngagementQuestion);
    }

    @PostMapping("/batch-save-or-update-questions")
    @Operation(summary = "Batch Save or Update Questions")
    public ResponseEntity<List<HumanResourceEngagementQuestion>> batchSaveOrUpdateQuestions(@RequestBody List<CreateHumanResourceEngagementBatchQuestionSaveDTO> questionDTOs) {
        List<HumanResourceEngagementQuestion> savedQuestions = humanResourceEngagementQuestionService.batchSaveOrUpdate(questionDTOs);
        // Returning the full entity is fine, or you could map back to DTOs for consistency.
        return ResponseEntity.ok(savedQuestions);
    }

    /**
     * Updates an existing engagement question.
     * @param updateEngagementQuestionContext The command object with updated question details.
     * @param questionId The ID of the question to update.
     * @return The updated HumanResourceEngagementQuestion entity.
     */
    @PutMapping("/update-question/{questionId}")
    @Operation(summary = "Update Question")
    public HumanResourceEngagementQuestion updateEngagementQuestion(@RequestBody CreateHumanResourceEngagementQuestion updateEngagementQuestionContext, @PathVariable Long questionId) {
        updateEngagementQuestionContext.setId(questionId);
        return  humanResourceEngagementQuestionService.update(updateEngagementQuestionContext);
    }

    /**
     * Retrieves all engagement questions that are not soft-deleted.
     * @return A collection of HumanResourceEngagementQuestion entities.
     */
    @GetMapping("/all-question")
    @Operation(summary = "Get All Question")
    public Collection<HumanResourceEngagementQuestion> getAllEngagementQuestion() {
        return humanResourceEngagementQuestionService.findAllAndDeletedIsFalse();
    }

    /**
     * Retrieves a page of engagement questions with pagination and sorting.
     * @param page The page number (0-indexed).
     * @param size The number of questions per page.
     * @param searchQuery An optional search query to filter questions.
     * @param sort An array for sorting criteria (e.g., "id,asc").
     * @return A page of HumanResourceEngagementQuestion entities.
     */
    @GetMapping("/all-questions-pageable")
    @Operation(summary = "Get All Questions Pageable")
    public Page<HumanResourceEngagementQuestion> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return humanResourceEngagementQuestionService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    /**
     * Retrieves a single engagement question by its ID.
     * @param questionId The ID of the question.
     * @return The HumanResourceEngagementQuestion entity.
     */
    @GetMapping("/get-question-by-id/{questionId}")
    @Operation(summary = "Get Question by id")
    public HumanResourceEngagementQuestion getEngagementQuestion(@PathVariable Long questionId) {
        return humanResourceEngagementQuestionService.findById(questionId);
    }

    /**
     * Activates or deactivates an engagement question.
     * @param questionId The ID of the question to modify.
     * @param status The new active status (true for active, false for inactive).
     * @return The updated HumanResourceEngagementQuestion entity.
     */
    @PutMapping("/activate-question/{questionId}/{status}")
    @Operation(summary = "Activate/Deactivate Question")
    public HumanResourceEngagementQuestion activateQuestion(
            @PathVariable("questionId") Long questionId,
            @PathVariable("status") boolean status) {
        return humanResourceEngagementQuestionService.activateOrDeactivate(questionId, status);
    }

    /**
     * Activates or deactivates an engagement question.
     * @param questionId The ID of the question to modify.
     * @param status The new active status (true for active, false for inactive).
     * @return The updated HumanResourceEngagementQuestion entity.
     */
    @GetMapping("/get-section-questions/{sectionId}")
    @Operation(summary = "Get Section Questions")
    public Collection<HumanResourceEngagementQuestion> getQuestionsBySection(@PathVariable Long sectionId) {
        return humanResourceEngagementQuestionService.findQuestionBySection(sectionId);
    }

    /**
     * Soft-deletes an engagement question by setting its 'deleted' flag to true.
     * @param questionId The ID of the question to soft-delete.
     */
    @DeleteMapping("/soft-delete-question/{questionId}")
    @Operation(summary = "Soft Delete question")
    public void softDelete(@PathVariable long questionId) {
        humanResourceEngagementQuestionService.pseudoDelete(questionId);
    }

    @PostMapping("/batch-soft-delete-questions")
    @Operation(summary = "Batch Soft Delete Questions")
    public ResponseEntity<Void> batchSoftDeleteQuestions(@RequestBody BatchDeleteDTO batchDeleteDTO) {
        humanResourceEngagementQuestionService.pseudoBatchDelete(batchDeleteDTO.getIds());
        return ResponseEntity.noContent().build();
    }

    /**
     * Permanently deletes an engagement question from the database.
     * @param questionId The ID of the question to delete.
     */
    @DeleteMapping("/delete-question/{questionId}")
    @Operation(summary = "Delete question by id")
    public void delete(@PathVariable Long questionId){
        humanResourceEngagementQuestionService.delete(questionId);
    }

    @PostMapping("/batch-delete-questions")
    @Operation(summary = "Batch Permanently Delete Questions")
    public ResponseEntity<Void> batchDeleteQuestions(@RequestBody BatchDeleteDTO batchDeleteDTO) {
        humanResourceEngagementQuestionService.batchDelete(batchDeleteDTO.getIds());
        return ResponseEntity.noContent().build();
    }
}
