package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveAttachmentType;
import com.edupack.Leave.context.services.HumanResourceLeaveAttachmentTypeService;
import com.edupack.Leave.context.services.commands.CreateLeaveAttachmentType;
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
 * @Package : com.edupack.Leave.api
 * @DATE : 05/22/2025
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourceLeaveAttachmentTypeController {
    private final HumanResourceLeaveAttachmentTypeService humanResourceLeaveAttachmentTypeService;

    public HumanResourceLeaveAttachmentTypeController(HumanResourceLeaveAttachmentTypeService humanResourceLeaveAttachmentTypeService) {
        this.humanResourceLeaveAttachmentTypeService = humanResourceLeaveAttachmentTypeService;
    }

    @PostMapping("/create-leave-attachment-type")
    @Operation(summary = "Create Human Resource Leave Attachment")
    public HumanResourceLeaveAttachmentType createLeaveAttachmentType(@RequestBody CreateLeaveAttachmentType createLeaveAttachmentType) {
        return humanResourceLeaveAttachmentTypeService.create(createLeaveAttachmentType);
    }

    @PutMapping("/update-leave-attachment-type/{leaveAttachmentTypeId}")
    @Operation(summary = "Update Human Resource Leave Attachment")
    public HumanResourceLeaveAttachmentType updateAttachmentType(@RequestBody CreateLeaveAttachmentType updateLeaveAttachmentType, @PathVariable Long leaveAttachmentTypeId) {
        updateLeaveAttachmentType.setId(leaveAttachmentTypeId);
        return humanResourceLeaveAttachmentTypeService.update(updateLeaveAttachmentType);
    }

    @Operation(summary = "Activate/Deactivate Human Resource Leave Attachment")
    @GetMapping("/activate-leave-attachment-type/{leaveAttachmentTypeId}/{status}")
    public HumanResourceLeaveAttachmentType activateAttachmentType(
            @PathVariable("leaveAttachmentTypeId") Long leaveAttachmentTypeId,
            @PathVariable("status") boolean status) {
        return humanResourceLeaveAttachmentTypeService.activateOrDeactivate(leaveAttachmentTypeId, status);
    }

    @GetMapping("/all-leave-attachment-types")
    @Operation(summary = "Get All Leave AttachmentTypes")
    public Collection<HumanResourceLeaveAttachmentType> getAllAttachmentTypes() {
        return  humanResourceLeaveAttachmentTypeService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-leave-attachment-types-pageable")
    @Operation(summary = "Get All Leave AttachmentTypes Pageable")
    public Page<HumanResourceLeaveAttachmentType> getAllPageableAttachmentTypes(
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
        return  humanResourceLeaveAttachmentTypeService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Leave Attachment")
    @GetMapping("/activate-leave-attachment-type/{leaveApplicationId}/{status}")
    public HumanResourceLeaveAttachmentType activatePayPeriod(
            @PathVariable("leaveApplicationId") Long leaveApplicationId,
            @PathVariable("status") boolean status) {
        return humanResourceLeaveAttachmentTypeService.activateOrDeactivate(leaveApplicationId, status);
    }

    @GetMapping("/get-leave-attachment-type-by-id/{leaveAttachmentTypeId}")
    @Operation(summary = "Get Human Resource Leave Attachment by id")
    public HumanResourceLeaveAttachmentType getLeaveType(@PathVariable Long leaveAttachmentTypeId) {
        return humanResourceLeaveAttachmentTypeService.findById(leaveAttachmentTypeId);
    }

    @DeleteMapping("/soft-delete-leave-attachment/{attachmentId}")
    @Operation(summary = "Delete vacant")
    public void softDelete(@PathVariable long attachmentId) {
        humanResourceLeaveAttachmentTypeService.pseudoDelete(attachmentId);
    }

    @DeleteMapping("/delete-leave-attachment-type/{attachmentId}")
    @Operation(summary = "Permanently Delete vacant")
    public void delete(@PathVariable long attachmentId) {
        humanResourceLeaveAttachmentTypeService.delete(attachmentId);
    }
}
