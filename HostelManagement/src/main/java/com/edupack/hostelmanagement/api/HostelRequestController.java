package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.Enums.HostelRequestStatus;
import com.edupack.hostelmanagement.Models.HostelRequest;
import com.edupack.hostelmanagement.services.HostelRequestService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collection;

@RestController
@Tag(name = "Hostel Management")
@RequestMapping("/v1/hostel")
public class HostelRequestController {

    private final HostelRequestService hostelRequestService;

    public HostelRequestController(HostelRequestService hostelRequestService) {
        this.hostelRequestService = hostelRequestService;
    }

    @PostMapping("/create-hostel-request-record")
    @Operation(summary = "Create hostel request")
    public HostelRequest createHostelRequest(@RequestBody CreateHostelRequest createHostelRequest) {
        return hostelRequestService.create(createHostelRequest);
    }

    @PutMapping("/update-hostel-request/{requestId}")
    @Operation(summary = "Update hostel request")
    public HostelRequest updateHostelRequest(@RequestBody CreateHostelRequest updateHostelRequest,
                                             @PathVariable long requestId) {
        updateHostelRequest.setId(requestId);
        return hostelRequestService.update(updateHostelRequest);
    }

    @GetMapping("/all-hostel-request")
    @Operation(summary = "Get all hostel requests")
    public Collection<HostelRequest> getAllHostelRequest() {
        return hostelRequestService.findAll();
    }

    @PutMapping("/hostel-request/{requestId}/status")
    @Operation(summary = "Approve, reject or cancel a hostel request")
    public HostelRequest updateStatus(@PathVariable long requestId,
                                      @RequestBody StatusUpdateRequest body) {
        return hostelRequestService.updateStatus(requestId, body.status(), body.adminNotes());
    }

    @PostMapping("/hostel-request/{requestId}/allocate")
    @Operation(summary = "Allocate a room to a hostel request and record check-in history")
    public HostelRequest allocate(@PathVariable long requestId,
                                  @RequestBody AllocationRequest body) {
        return hostelRequestService.allocate(requestId, body.roomId(), body.checkInDate(),
                body.checkOutDate(), body.adminNotes());
    }

    @DeleteMapping("/delete-hostel-request/{requestId}")
    @Operation(summary = "Permanently delete hostel request")
    public HostelRequest delete(@PathVariable long requestId) {
        hostelRequestService.delete(requestId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel-request/{requestId}")
    @Operation(summary = "Soft delete hostel request")
    public HostelRequest softDelete(@PathVariable long requestId) {
        hostelRequestService.pseudoDelete(requestId);
        return null;
    }

    public record StatusUpdateRequest(HostelRequestStatus status, String adminNotes) {
    }

    public record AllocationRequest(Long roomId, LocalDate checkInDate, LocalDate checkOutDate,
                                    String adminNotes) {
    }
}
