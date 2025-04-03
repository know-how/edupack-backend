package com.edupack.parameters.holidays.api;

import com.edupack.parameters.holidays.context.Holiday;
import com.edupack.parameters.holidays.context.HolidayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.val;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Date;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@RestController
@RequestMapping("/v1/holidays")
@Api(tags = "Holidays")
public class HolidaysRestController {

    private final HolidayService holidayService;

    public HolidaysRestController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @ApiOperation("Add Holiday")
    @PostMapping
    public Holiday addHoliday(@RequestParam LocalDate date){
//        val localDate = LocalDate.now().parse(date, DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        return holidayService.add(date);
    }

    @ApiOperation("Delete Holiday")
    @DeleteMapping("/{id}")
    public void deleteHoliday(@PathVariable("id") long id){
        holidayService.delete(id);
    }

    @ApiOperation("Get All Holidays")
    @GetMapping
    public Collection<Holiday> getAllHolidays(){
        return holidayService.findAll();
    }

}
