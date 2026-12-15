package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelRoomCategory;
import com.edupack.hostelmanagement.services.HostelRoomCategoryService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRoomCategory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
public class HostelRoomCategoryController {
    /* Created by knowhow on 28/7/2023 */

    private final HostelRoomCategoryService hostelRoomCategoryService;

    public HostelRoomCategoryController(HostelRoomCategoryService hostelRoomCategoryService) {
        this.hostelRoomCategoryService = hostelRoomCategoryService;
    }


    @PostMapping("/create-hostel-room-category-record")
    @Operation(summary = "Create hostel Room Category record")
    public HostelRoomCategory createHostelRoomCategory(@RequestBody CreateHostelRoomCategory createHostelRoomCategory) {
        return hostelRoomCategoryService.create(createHostelRoomCategory);
    }

    @PutMapping("/update-hostel-room-category/{categoryId}")
    @Operation(summary = "Update hostel Room Category")
    public HostelRoomCategory updateHostelRoomCategory(@RequestBody CreateHostelRoomCategory updateHostelRoomCategory, @PathVariable long categoryId) {
        updateHostelRoomCategory.setId(categoryId);
        return hostelRoomCategoryService.update(updateHostelRoomCategory);
    }

    @GetMapping("/all-hostel-room-category")
    @Operation(summary = "Get all hostel Room Category")
    public Collection<HostelRoomCategory> getAllHostelRoomCategory (){

        return hostelRoomCategoryService.findAll();
    }

    @GetMapping("/all-hostel-room-category-pageable")
    @Operation(summary = "Get paginated hostel room categories")
    public Page<HostelRoomCategory> getCategoryPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "searchQuery", required = false) String searchQuery,
            @RequestParam(value = "sort", required = false) String[] sort) {
        String property = "id";
        Sort.Direction direction = Sort.Direction.ASC;
        if (sort != null && sort.length > 0 && sort[0] != null && !sort[0].isBlank()) {
            property = sort[0];
            if (sort.length > 1 && "desc".equalsIgnoreCase(sort[1])) {
                direction = Sort.Direction.DESC;
            }
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, property));
        return hostelRoomCategoryService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/activate-hostel-room-category/{categoryId}/{status}")
    @Operation(summary = "Activate or deactivate a hostel room category")
    public HostelRoomCategory activate(@PathVariable long categoryId, @PathVariable boolean status) {
        return hostelRoomCategoryService.activateOrDeactivate(categoryId, status);
    }

    @DeleteMapping("/delete-hostel-room-category/{categoryId}")
    @Operation(summary = "Permanently Delete hostel Room Category")
    public HostelRoomCategory delete(@PathVariable long categoryId) {
        hostelRoomCategoryService.delete(categoryId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel-room-category/{categoryId}")
    @Operation(summary = "Delete hostel Room Category")
    public HostelRoomCategory softDelete(@PathVariable long categoryId) {
        hostelRoomCategoryService.pseudoDelete(categoryId);
        return null;
    }
}
 