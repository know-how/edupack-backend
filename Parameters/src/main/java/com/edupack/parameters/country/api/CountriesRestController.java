package com.edupack.parameters.country.api;

import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.country.context.CountryService;
import com.edupack.parameters.country.context.CreateCountryCommand;
import com.edupack.parameters.country.context.UpdateCountryCommand;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toList;

@RestController
@Api(tags = "Countries")
@RequestMapping("/v1/countries")
public class CountriesRestController {

    private final CountryService countryService;

    public CountriesRestController(CountryService countryService) {
        this.countryService = countryService;
    }

    @GetMapping
    @ApiOperation("Get Countries Paginated")
    public Page<Country> findAll(@PageableDefault(sort = "name")Pageable pageable,
                                 @RequestParam(name = "search", required = false) String search){
        return countryService.findAll(pageable, search);
    }

    @GetMapping("/all")
    @ApiOperation("Get all Countries")
    public Collection<Country> findAll(){
        return countryService.findAll().stream()
                .sorted(comparing(Country::getName))
                .collect(toList());
    }

    @PostMapping
    @ApiOperation("Create a Country")
    public Country createCountry(@RequestBody CreateCountryCommand createCountryCommand){
        return countryService.create(createCountryCommand);
    }

    @PutMapping("/{id}")
    @ApiOperation("Update a Country")
    public Country updateCountry(@PathVariable long id, @RequestBody UpdateCountryCommand updateCountryCommand){
        updateCountryCommand.setId(id);
        return countryService.update(updateCountryCommand);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("Delete a Country")
    public void deleteCountry(@PathVariable long id){
        countryService.delete(id);
    }

}
