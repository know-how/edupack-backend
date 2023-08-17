package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelRoomCategory;
import com.edupack.hostelmanagement.services.HostelRoomCategoryService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRoomCategory;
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
public class HostelRoomCategoryController {
    /* Created by knowhow on 28/7/2023 */

    private final HostelRoomCategoryService hostelRoomCategoryService;

    public HostelRoomCategoryController(HostelRoomCategoryService hostelRoomCategoryService) {
        this.hostelRoomCategoryService = hostelRoomCategoryService;
    }


    @PostMapping("/create-hostel-room-category-record")
    @ApiOperation("Create hostel Room Category record")
    public HostelRoomCategory createHostelRoomCategory(@RequestBody CreateHostelRoomCategory createHostelRoomCategory) {
        return hostelRoomCategoryService.create(createHostelRoomCategory);
    }

    @PutMapping("/update-hostel-room-category/{categoryId}")
    @ApiOperation("Update hostel Room Category")
    public HostelRoomCategory updateHostelRoomCategory(@RequestBody CreateHostelRoomCategory updateHostelRoomCategory, @PathVariable long categoryId) {
        updateHostelRoomCategory.setId(categoryId);
        return hostelRoomCategoryService.update(updateHostelRoomCategory);
    }

    @GetMapping("/all-hostel-room-category")
    @ApiOperation("Get all hostel Room Category")
    public Collection<HostelRoomCategory> getAllHostelRoomCategory (){

        return hostelRoomCategoryService.findAll();
    }

    @DeleteMapping("/delete-hostel-room-category/{categoryId}")
    @ApiOperation("Permanently Delete hostel Room Category")
    public HostelRoomCategory delete(@PathVariable long categoryId) {
        hostelRoomCategoryService.delete(categoryId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel-room-category/{categoryId}")
    @ApiOperation("Delete hostel Room Category")
    public HostelRoomCategory softDelete(@PathVariable long categoryId) {
        hostelRoomCategoryService.pseudoDelete(categoryId);
        return null;
    }
}
 