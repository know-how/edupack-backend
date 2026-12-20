package com.edupack.parameters.country.api;

import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.country.context.CountryCatalog;
import com.edupack.parameters.country.context.CountryService;
import com.edupack.parameters.country.context.CreateCountryCommand;
import com.edupack.parameters.country.context.UpdateCountryCommand;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toList;

@RestController
@Tag(name = "System Settings")
@RequestMapping("/v1/settings/countries")
@AllArgsConstructor
public class CountriesRestController {

    private final CountryService countryService;

    @GetMapping
    @Operation(summary = "Get Countries Paginated")
    public Page<Country> findAll(@PageableDefault(sort = "name") Pageable pageable,
                                 @RequestParam(name = "search", required = false) String search) {
        return countryService.findAll(pageable, search);
    }

    @GetMapping("/all")
    @Operation(summary = "Get all Countries")
    public Collection<Country> findAll() {
        return countryService.findAll().stream().sorted(comparing(Country::getName)).collect(toList());
    }

    @GetMapping("/catalog")
    @Operation(summary = "Complete ISO country catalogue with dial codes, currencies and regions")
    public Collection<CountryCatalog.CountryEntry> catalog() {
        return CountryCatalog.all();
    }

    @GetMapping("/catalog/{code}")
    public CountryCatalog.CountryEntry catalogEntry(@PathVariable String code) {
        return CountryCatalog.find(code);
    }

    @GetMapping("/default")
    @Operation(summary = "Get the default country / headquarters country")
    public Country defaultCountry() {
        return countryService.getDefaultCountry();
    }

    @PutMapping("/{id}/default")
    @Operation(summary = "Set the default country / headquarters country")
    public Country setDefaultCountry(@PathVariable long id) {
        return countryService.setDefaultCountry(id);
    }

    @PostMapping
    @Operation(summary = "Create a Country")
    public Country createCountry(@RequestBody CreateCountryCommand createCountryCommand) {
        return countryService.create(createCountryCommand);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a Country")
    public Country updateCountry(@PathVariable long id, @RequestBody UpdateCountryCommand updateCountryCommand) {
        updateCountryCommand.setId(id);
        return countryService.update(updateCountryCommand);
    }

    @Operation(summary = "Activate/Deactivate Country")
    @GetMapping("/activate-country{countryId}/{status}")
    public Country activateCountry(@PathVariable("countryId") Long countryId, @PathVariable("status") boolean status) {
        return countryService.activateOrDeactivate(countryId, status);
    }

    @DeleteMapping("/delete-country/{countryId}")
    @Operation(summary = "Permanently Delete country")
    public void delete(@PathVariable long countryId) {
        countryService.delete(countryId);
    }

    @DeleteMapping("/delete-leave-type/{countryId}")
    @Operation(summary = "Delete country by id")
    public void delete(@PathVariable Long countryId) {
        countryService.delete(countryId);
    }
}
