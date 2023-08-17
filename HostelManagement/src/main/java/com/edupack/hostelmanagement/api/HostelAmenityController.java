package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelAmenity;
import com.edupack.hostelmanagement.services.HostelAmenityService;
import com.edupack.hostelmanagement.services.commands.CreateHostelAmenity;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.api
 * @Date 28/7/2023
 */
@RestController
@Api("Hostel Management")
@RequestMapping("/v1/hostel")
public class HostelAmenityController {
    /* Created by knowhow on 28/7/2023 */

    private final HostelAmenityService hostelAmenityService;

    public HostelAmenityController(HostelAmenityService hostelAmenityService) {
        this.hostelAmenityService = hostelAmenityService;
    }

    @PostMapping("/create-hostel-amenity")
    @ApiOperation("Create hostel amenity")
    public HostelAmenity createHostelAmenity(@RequestBody CreateHostelAmenity createHostelAmenity) {
        return hostelAmenityService.create(createHostelAmenity);
    }

    @PutMapping("/update-hostel-amenity/{amenityId}")
    @ApiOperation("Update hostel amenity")
    public HostelAmenity updateHostelAmenity(@RequestBody CreateHostelAmenity updateHostelAmenity, @PathVariable long amenityId) {
        updateHostelAmenity.setId(amenityId);
        return hostelAmenityService.update(updateHostelAmenity);
    }

    @GetMapping("/all-hostel-amenity")
    @ApiOperation("Get all hostel amenity")
    public Collection<HostelAmenity> getAllHostelAmenity (){
        return hostelAmenityService.findAll();
    }

    @DeleteMapping("/delete-hostel-amenity/{amenityId}")
    @ApiOperation("Permanently Delete amenity")
    public HostelAmenity delete(@PathVariable long amenityId) {
        hostelAmenityService.delete(amenityId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel-amenity/{amenityId}")
    @ApiOperation("Delete amenity")
    public HostelAmenity softDelete(@PathVariable long amenityId) {
        hostelAmenityService.pseudoDelete(amenityId);
        return null;
    }
}
 