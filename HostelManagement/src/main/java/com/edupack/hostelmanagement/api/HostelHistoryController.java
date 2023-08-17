package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelHistory;
import com.edupack.hostelmanagement.services.HostelHistoryService;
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
public class HostelHistoryController {
    /* Created by knowhow on 28/7/2023 */

    private final HostelHistoryService hostelHistoryService;

    public HostelHistoryController(HostelHistoryService hostelHistoryService) {
        this.hostelHistoryService = hostelHistoryService;
    }


//    @PostMapping("/create-hostel-history")
//    @ApiOperation("Create hostel ")
//    public HostelHistory createHostelHistory(@RequestBody CreateHostelHistory createHostelHistory) {
//        return hostelHistoryService.create(createHostelHistory);
//    }

    @GetMapping("/all-hostel-history")
    @ApiOperation("Get all hostel history")
    public Collection<HostelHistory> getAllHostelHistory (){
        return hostelHistoryService.findAll();
    }

    @DeleteMapping("/delete-hostel/{historyId}")
    @ApiOperation("Permanently Delete hostel")
    public HostelHistory delete(@PathVariable long historyId) {
        hostelHistoryService.delete(historyId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel/{historyId}")
    @ApiOperation("Delete hostel")
    public HostelHistory softDelete(@PathVariable long historyId) {
        hostelHistoryService.pseudoDelete(historyId);
        return null;
    }
}
 