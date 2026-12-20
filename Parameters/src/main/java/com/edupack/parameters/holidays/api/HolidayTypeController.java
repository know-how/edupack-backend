package com.edupack.parameters.holidays.api;

import com.edupack.parameters.holidays.context.Models.HolidayType;
import com.edupack.parameters.holidays.context.services.HolidayTypeService;
import com.edupack.parameters.holidays.context.services.commands.HolidayTypeCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/parameters/holiday-types")
@Tag(name = "Parameters holiday types")
@RequiredArgsConstructor
public class HolidayTypeController {

    private final HolidayTypeService holidayTypeService;

    @GetMapping("/all")
    @Operation(summary = "List holiday types")
    public List<HolidayType> all() {
        return holidayTypeService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a holiday type")
    public HolidayType get(@PathVariable Long id) {
        return holidayTypeService.findById(id);
    }

    @PostMapping("/create")
    @Operation(summary = "Create a holiday type")
    public HolidayType create(@RequestBody HolidayTypeCommand command) {
        return holidayTypeService.create(command);
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Update a holiday type")
    public HolidayType update(@PathVariable Long id, @RequestBody HolidayTypeCommand command) {
        return holidayTypeService.update(id, command);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Delete a holiday type")
    public Map<String, Object> delete(@PathVariable Long id) {
        holidayTypeService.delete(id);
        return Map.of("message", "Holiday type deleted");
    }
}
