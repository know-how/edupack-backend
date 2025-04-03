package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveExtension;
import com.edupack.Leave.context.services.HumanResourceLeaveExtensionService;
import com.edupack.Leave.context.services.commands.CreateLeaveExtension;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.api
 * @DATE : 01/24/2025
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourceLeaveExtensionController {
    private final HumanResourceLeaveExtensionService humanResourceLeaveExtensionService;

    public HumanResourceLeaveExtensionController(HumanResourceLeaveExtensionService humanResourceLeaveExtensionService) {
        this.humanResourceLeaveExtensionService = humanResourceLeaveExtensionService;
    }

    @PostMapping("/create-leaveExtension")
    @Operation(summary = "Create HumanResourceLeaveExtension")
    public HumanResourceLeaveExtension createLeaveExtension(@RequestBody CreateLeaveExtension createLeaveExtension) {
        return humanResourceLeaveExtensionService.create(createLeaveExtension);
    }
    @PutMapping("/update-leaveExtension/{leaveExtensionId}")
    @Operation(summary = "Update HumanResourceLeaveExtension")
    public HumanResourceLeaveExtension updateLeaveExtension(@RequestBody CreateLeaveExtension updateLeaveExtensionContext, @PathVariable Long leaveExtensionId) {
        updateLeaveExtensionContext.setId(leaveExtensionId);
        return humanResourceLeaveExtensionService.update(updateLeaveExtensionContext);
    }

    @GetMapping("/all-leave-extension")
    @Operation(summary = "Get All Leave Extension")
    public Collection<HumanResourceLeaveExtension> getAllLeaveExtensions() {
        return  humanResourceLeaveExtensionService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Activate/Deactivate HumanResourceLeaveExtension")
    @GetMapping("/activate-leaveExtension/{leaveExtensionId}/{status}")
    public HumanResourceLeaveExtension activatePayroll(
            @PathVariable("leaveExtensionId") Long leaveExtensionId,
            @PathVariable("status") boolean status) {
        return humanResourceLeaveExtensionService.activateOrDeactivate(leaveExtensionId, status);
    }

    @GetMapping("/get-leave-type-by-id/{leaveExtensionId}")
    @Operation(summary = "Get HumanResourceLeaveExtension by id")
    public HumanResourceLeaveExtension getPayroll(@PathVariable Long leaveExtensionId) {
        return humanResourceLeaveExtensionService.findById(leaveExtensionId);
    }

    @DeleteMapping("/delete-leave-type/{leaveExtensionId}")
    @Operation(summary = "Delete leave type by id")
    public void delete(@PathVariable Long leaveExtensionId){
        humanResourceLeaveExtensionService.delete(leaveExtensionId);
    }
}
