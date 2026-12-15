package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelHistory;
import com.edupack.hostelmanagement.services.HostelHistoryService;
import com.edupack.hostelmanagement.services.commands.CreateHostelHistory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@Tag(name = "Hostel Management")
@RequestMapping("/v1/hostel")
public class HostelHistoryController {

    private final HostelHistoryService hostelHistoryService;

    public HostelHistoryController(HostelHistoryService hostelHistoryService) {
        this.hostelHistoryService = hostelHistoryService;
    }

    @PostMapping("/create-hostel-history")
    @Operation(summary = "Create a hostel check-in history record")
    public HostelHistory createHostelHistory(@RequestBody CreateHostelHistory createHostelHistory) {
        return hostelHistoryService.create(createHostelHistory);
    }

    @PutMapping("/update-hostel-history/{historyId}")
    @Operation(summary = "Update a hostel history record")
    public HostelHistory updateHostelHistory(@RequestBody CreateHostelHistory updateHostelHistory,
                                             @PathVariable long historyId) {
        updateHostelHistory.setId(historyId);
        return hostelHistoryService.update(updateHostelHistory);
    }

    @GetMapping("/all-hostel-history")
    @Operation(summary = "Get all hostel history")
    public Collection<HostelHistory> getAllHostelHistory() {
        return hostelHistoryService.findAll();
    }

    @DeleteMapping("/delete-hostel-history/{historyId}")
    @Operation(summary = "Permanently delete hostel history")
    public HostelHistory delete(@PathVariable long historyId) {
        hostelHistoryService.delete(historyId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel-history/{historyId}")
    @Operation(summary = "Soft delete hostel history")
    public HostelHistory softDelete(@PathVariable long historyId) {
        hostelHistoryService.pseudoDelete(historyId);
        return null;
    }
}
