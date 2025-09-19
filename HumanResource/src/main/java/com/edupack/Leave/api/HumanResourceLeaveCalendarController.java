package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveCalendar;
import com.edupack.Leave.context.services.HumanResourceLeaveCalendarService;
import com.edupack.Leave.context.services.commands.CreateLeaveCalendar;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.api
 * @DATE : 01/24/2025
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourceLeaveCalendarController {
    private final HumanResourceLeaveCalendarService humanResourceLeaveCalendarService;

    public HumanResourceLeaveCalendarController(HumanResourceLeaveCalendarService humanResourceLeaveCalendarService) {
        this.humanResourceLeaveCalendarService = humanResourceLeaveCalendarService;
    }

    @PostMapping("/create-leave-carry-over")
    @Operation(summary = "Create Leave Calendar")
    public HumanResourceLeaveCalendar createLeaveCalendar(@RequestBody CreateLeaveCalendar createLeaveCalendar){
        return  humanResourceLeaveCalendarService.create(createLeaveCalendar);
    }

    @PutMapping("/update-leave-carry-over/{leaveCalendarId}")
    @Operation(summary = "Update Leave Calendar")
    public HumanResourceLeaveCalendar updateLeaveCalendar(@RequestBody CreateLeaveCalendar updateLeaveCalendarContext, @PathVariable Long leaveCalendarId){
        updateLeaveCalendarContext.setId(leaveCalendarId);
        return humanResourceLeaveCalendarService.update(updateLeaveCalendarContext);
    }
    @GetMapping("/all-leave-carry-overs")
    @Operation(summary = "Get All Leave Calendars")
    public Collection<HumanResourceLeaveCalendar> getAllLeaveCalendar(){
        return   humanResourceLeaveCalendarService.findAll();
    }
    @GetMapping("/get-leave-carry-over-by-id/{leaveCalendarId}")
    @Operation(summary = "Get Leave Calendar by id")
    public HumanResourceLeaveCalendar getLeaveCalendarById(@PathVariable Long leaveCalendarId){
        return humanResourceLeaveCalendarService.findById(leaveCalendarId);
    }
    @DeleteMapping("/delete-leave-carry-over/{leaveCalendarId}")
    @Operation(summary = "Delete Leave Calendar by id")
    public void delete(@PathVariable Long leaveCalendarId){
        humanResourceLeaveCalendarService.delete(leaveCalendarId);
    }
}
