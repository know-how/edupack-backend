package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelDetail;
import com.edupack.hostelmanagement.services.HostelDetailsService;
import com.edupack.hostelmanagement.services.commands.CreateHostel;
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
public class HostelDetailController {
    /* Created by knowhow on 28/7/2023 */
    private final HostelDetailsService hostelDetailsService;

    public HostelDetailController(HostelDetailsService hostelDetailsService) {
        this.hostelDetailsService = hostelDetailsService;
    }


    @PostMapping("/create-hostel")
    @ApiOperation("Create hostel")
    public HostelDetail createHostelDetail(@RequestBody CreateHostel createHostel) {
        return hostelDetailsService.create(createHostel);
    }

    @PutMapping("/update-hostel/{hostelId}")
    @ApiOperation("Update hostel")
    public HostelDetail updateHostelDetail(@RequestBody CreateHostel updateHostelDetail, @PathVariable long hostelId) {
        updateHostelDetail.setId(hostelId);
        return hostelDetailsService.update(updateHostelDetail);
    }

    @GetMapping("/all-hostel")
    @ApiOperation("Get all hostel hostel")
    public Collection<HostelDetail> getAllHostelDetail (){
        return hostelDetailsService.findAll();
    }

    @DeleteMapping("/delete-hostel/{hostelId}")
    @ApiOperation("Permanently Delete hostel")
    public HostelDetail delete(@PathVariable long hostelId) {
        hostelDetailsService.delete(hostelId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel/{hostelId}")
    @ApiOperation("Delete hostel")
    public HostelDetail softDelete(@PathVariable long hostelId) {
        hostelDetailsService.pseudoDelete(hostelId);
        return null;
    }
}
 