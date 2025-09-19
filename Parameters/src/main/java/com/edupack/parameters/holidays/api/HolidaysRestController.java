package com.edupack.parameters.holidays.api;

import com.edupack.parameters.holidays.context.Models.Holiday;
import com.edupack.parameters.holidays.context.services.HolidayService;
import com.edupack.parameters.holidays.context.services.commands.CreateHoliday;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collection;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@RestController
@RequestMapping("/v1/parameters/holidays")
@Tag(name = "Parameters holidays")
@AllArgsConstructor
public class HolidaysRestController {

    private final HolidayService holidayService;

    @ApiOperation("Add Holiday")
    @PostMapping("/create-holiday")
    public Holiday addHoliday(@RequestBody CreateHoliday createHoliday) {
//        val localDate = LocalDate.now().parse(date, DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        return holidayService.create(createHoliday);
    }

    @PutMapping("/update-holiday/{holidayId}")
    @Operation(summary = "Update holiday")
    public Holiday updatePayroll(@RequestBody CreateHoliday updateHoliday, @PathVariable Long holidayId) {
        updateHoliday.setId(holidayId);
        return holidayService.update(updateHoliday);
    }

    @ApiOperation("Get All Holidays")
    @GetMapping("all-holidays")
    public Collection<Holiday> getAllHolidays(){
        return holidayService.findAll();
    }

    @GetMapping("/all-holidays-pageable")
    @Operation(summary = "Get All Leave Types Pageable")
    public Page<Holiday> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  holidayService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @ApiOperation("Get all holidays for a specific year")
    @GetMapping("/holidays-by-year")
    public Collection<Holiday> getHolidaysByYear(@RequestParam("year") int year) {
        return holidayService.findByYear(year);
    }

    @Operation(summary = "Activate/Deactivate Human Resource Leave Type")
    @GetMapping("/activate-holiday/{holidayId}/{status}")
    public Holiday activateLeaveType(
            @PathVariable("holidayId") Long holidayId,
            @PathVariable("status") boolean status) {
        return holidayService.activateOrDeactivate(holidayId, status);
    }

    @GetMapping("/get-holiday-by-id/{holidayId}")
    @Operation(summary = "Get Holiday by id")
    public Holiday getLeaveType(@PathVariable Long holidayId) {
        return holidayService.findById(holidayId);
    }

    @DeleteMapping("/delete-holiday/{holidayId}")
    @Operation(summary = "Permanently Delete holiday")
    public void delete(@PathVariable long holidayId) {
        holidayService.delete(holidayId);
    }

    @DeleteMapping("/soft-delete-holiday/{holidayId}")
    @Operation(summary = "Delete holiday by id")
    public void softDelete(@PathVariable Long holidayId){
        holidayService.pseudoDelete(holidayId);
    }

}
