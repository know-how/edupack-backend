package com.edupack.parameters.holidays.api;

import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.Models.HolidayGenerationHistory;
import com.edupack.parameters.holidays.context.Repositories.HolidayGenerationHistoryRepository;
import com.edupack.parameters.holidays.context.services.HolidayDefinitionService;
import com.edupack.parameters.holidays.context.services.HolidayGenerationService;
import com.edupack.parameters.holidays.context.services.HolidayTemplateCatalog;
import com.edupack.parameters.holidays.context.services.commands.CreateHolidayDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.holidays.api
 * @DATE : 09/18/2025-14:38
 */
@RestController
@RequestMapping("/v1/parameters/holidays-definition")
@Tag(name = "Parameters holidays definition")
@AllArgsConstructor
public class HolidayDefinitionController {
    private final HolidayDefinitionService holidayDefinitionService;
    private final HolidayGenerationService holidayGenerationService;
    private final HolidayGenerationHistoryRepository holidayGenerationHistoryRepository;

    @PostMapping("/generate-for-country/{countryCode}")
    @Operation(summary = "Auto-populate holiday definitions and generate holidays for a country and year")
    public Map<String, Object> generateForCountry(@PathVariable String countryCode,
                                                  @RequestParam(required = false) Integer year,
                                                  Principal principal) {
        int targetYear = year == null ? LocalDate.now().getYear() : year;
        return holidayGenerationService.generateAndRecord(targetYear, countryCode, "MANUAL",
                principal == null ? "system" : principal.getName());
    }

    @PostMapping("/generate-all-countries")
    @Operation(summary = "Generate holidays for all configured countries and years")
    public List<Map<String, Object>> generateAll(@RequestParam(required = false) Integer year, Principal principal) {
        int targetYear = year == null ? LocalDate.now().getYear() + 1 : year;
        return holidayGenerationService.generateForAllCountries(targetYear, "MANUAL",
                principal == null ? "system" : principal.getName());
    }

    @GetMapping("/generation-history")
    @Operation(summary = "Holiday generation history per country and year")
    public List<HolidayGenerationHistory> generationHistory(@RequestParam(required = false) String countryCode) {
        if (countryCode != null && !countryCode.isBlank()) {
            return holidayGenerationHistoryRepository
                    .findByCountryCodeAndDeletedFalseOrderByHolidayYearDescGeneratedAtDesc(countryCode.toUpperCase());
        }
        return holidayGenerationHistoryRepository.findByDeletedFalseOrderByGeneratedAtDescIdDesc();
    }

    @GetMapping("/templates/{countryCode}")
    @Operation(summary = "Default holiday templates for a country")
    public List<HolidayTemplateCatalog.Template> templates(@PathVariable String countryCode) {
        return HolidayTemplateCatalog.forCountry(countryCode.toUpperCase());
    }

    /**
     * Consolidates create and update logic into a single method.
     * It checks if the CreateHolidayDefinition object has an ID to determine if it's an update or a new creation.
     */
    @PostMapping("/save")
    @Operation(summary = "Save or update a holiday definition")
    public HolidayDefinition saveHolidayDefinition(@RequestBody CreateHolidayDefinition createHolidayDefinition) {
        if (createHolidayDefinition.getId() != null) {
            // If an ID exists, it's an update operation
            return holidayDefinitionService.update(createHolidayDefinition);
        } else {
            // If no ID exists, it's a create operation
            return holidayDefinitionService.create(createHolidayDefinition);
        }
    }

    @Operation(summary = "Get All HolidayDefinitions")
    @GetMapping("all-holiday-definitions")
    public Collection<HolidayDefinition> getAllHolidayDefinitions(){
        return holidayDefinitionService.findAll();
    }

    @GetMapping("/all-pageable")
    @Operation(summary = "Get All Leave Types Pageable")
    public Page<HolidayDefinition> getAllPageableTypes(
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
        return  holidayDefinitionService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Human Resource Leave Type")
    @GetMapping("/activate/{holidayId}/{status}")
    public HolidayDefinition activateLeaveType(
            @PathVariable("holidayId") Long holidayId,
            @PathVariable("status") boolean status) {
        return holidayDefinitionService.activateOrDeactivate(holidayId, status);
    }

    @GetMapping("/get-by-id/{holidayId}")
    @Operation(summary = "Get HolidayDefinition by id")
    public HolidayDefinition getLeaveType(@PathVariable Long holidayId) {
        return holidayDefinitionService.findById(holidayId);
    }

    @DeleteMapping("/delete/{holidayId}")
    @Operation(summary = "Permanently Delete holiday")
    public void delete(@PathVariable long holidayId) {
        holidayDefinitionService.delete(holidayId);
    }

    @DeleteMapping("/soft-delete/{holidayId}")
    @Operation(summary = "Delete holiday definition by id")
    public void softDelete(@PathVariable Long holidayId){
        holidayDefinitionService.pseudoDelete(holidayId);
    }
}
