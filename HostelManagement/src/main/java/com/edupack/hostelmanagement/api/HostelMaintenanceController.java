package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelMaintenance;
import com.edupack.hostelmanagement.services.HostelMaintenanceService;
import com.edupack.hostelmanagement.services.commands.CreateHostelMaintenance;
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
public class HostelMaintenanceController {
    /* Created by knowhow on 28/7/2023 */
    private final HostelMaintenanceService hostelMaintenanceService;

    public HostelMaintenanceController(HostelMaintenanceService hostelMaintenanceService) {
        this.hostelMaintenanceService = hostelMaintenanceService;
    }


    @PostMapping("/create-hostel-maintenance-record")
    @ApiOperation("Create hostel maintenance record")
    public HostelMaintenance createHostelMaintenance(@RequestBody CreateHostelMaintenance createHostelMaintenance) {
        return hostelMaintenanceService.create(createHostelMaintenance);
    }

    @PutMapping("/update-hostel-maintenance/{maintenanceId}")
    @ApiOperation("Update hostel Maintenance")
    public HostelMaintenance updateHostelMaintenance(@RequestBody CreateHostelMaintenance updateHostelMaintenance, @PathVariable long maintenanceId) {
        updateHostelMaintenance.setId(maintenanceId);
        return hostelMaintenanceService.update(updateHostelMaintenance);
    }

    @GetMapping("/all-hostel-maintenance")
    @ApiOperation("Get all hostel maintenance")
    public Collection<HostelMaintenance> getAllHostelMaintenance (){

        return hostelMaintenanceService.findAll();
    }

    @DeleteMapping("/delete-hostel-maintenance/{maintenanceId}")
    @ApiOperation("Permanently Delete hostel Maintenance")
    public HostelMaintenance delete(@PathVariable long maintenanceId) {
        hostelMaintenanceService.delete(maintenanceId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel-maintenance/{maintenanceId}")
    @ApiOperation("Delete hostel")
    public HostelMaintenance softDelete(@PathVariable long maintenanceId) {
        hostelMaintenanceService.pseudoDelete(maintenanceId);
        return null;
    }
}
 