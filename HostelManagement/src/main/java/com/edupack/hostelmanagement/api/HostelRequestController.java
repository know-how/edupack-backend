package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelRequest;
import com.edupack.hostelmanagement.services.HostelRequestService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;

import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.api
 * @Date 28/7/2023
 */
@RestController
@Tag(name = "Hostel Management")
@RequestMapping("/v1/hostel")
public class HostelRequestController {
    /* Created by knowhow on 28/7/2023 */

    private final HostelRequestService hostelRequestService;

    public HostelRequestController(HostelRequestService hostelRequestService) {
        this.hostelRequestService = hostelRequestService;
    }


    @PostMapping("/create-hostel-request-record")
    @Operation(summary = "Create hostel Request record")
    public HostelRequest createHostelRequest(@RequestBody CreateHostelRequest createHostelRequest) {
        return hostelRequestService.create(createHostelRequest);
    }

    @PutMapping("/update-hostel-request/{requestId}")
    @Operation(summary = "Update hostel Request")
    public HostelRequest updateHostelRequest(@RequestBody CreateHostelRequest updateHostelRequest, @PathVariable long requestId) {
        updateHostelRequest.setId(requestId);
        return hostelRequestService.update(updateHostelRequest);
    }

    @GetMapping("/all-hostel-request")
    @Operation(summary = "Get all hostel Request")
    public Collection<HostelRequest> getAllHostelRequest (){

        return hostelRequestService.findAll();
    }

    @DeleteMapping("/delete-hostel-request/{requestId}")
    @Operation(summary = "Permanently Delete hostel Request")
    public HostelRequest delete(@PathVariable long requestId) {
        hostelRequestService.delete(requestId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel-request/{requestId}")
    @Operation(summary = "Delete hostel Request")
    public HostelRequest softDelete(@PathVariable long requestId) {
        hostelRequestService.pseudoDelete(requestId);
        return null;
    }
}
 