package com.edupack.parameters.lookup;

import com.edupack.commons.lookup.LookupItem;
import com.edupack.commons.lookup.LookupPage;
import com.edupack.commons.lookup.LookupSupport;
import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.country.context.CountryDao;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Parameters Lookups")
@RequestMapping("/v1/settings/lookup")
@RequiredArgsConstructor
public class ParameterLookupController {
    private final SystemCurrencyRepository currencyRepository;
    private final CountryDao countryDao;

    @GetMapping("/currencies")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable lookup for configured currencies")
    public LookupPage currencies(@RequestParam(required = false) String search,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "20") int size) {
        List<LookupItem> items = currencyRepository.findAll().stream()
                .filter(c -> !c.isDeleted())
                .map(c -> {
                    Map<String, Object> meta = new LinkedHashMap<>();
                    meta.put("name", c.getName());
                    meta.put("symbol", c.getSymbol());
                    meta.put("defaultCurrency", c.isDefaultCurrency());
                    meta.put("active", c.isActive());
                    return new LookupItem(c.getId(), c.getName() + " (" + c.getCode() + ")", c.getCode(), meta);
                }).toList();
        return LookupSupport.page(items, search, page, size);
    }

    @GetMapping("/countries")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable lookup for configured countries")
    public LookupPage countries(@RequestParam(required = false) String search,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "20") int size) {
        List<LookupItem> items = countryDao.findAll().stream()
                .filter(c -> !c.isDeleted())
                .map(c -> {
                    Map<String, Object> meta = new LinkedHashMap<>();
                    meta.put("name", c.getName());
                    meta.put("dialCode", c.getDialCode());
                    meta.put("currencyCode", c.getCurrencyCode());
                    meta.put("region", c.getRegion());
                    meta.put("defaultCountry", c.getDefaultCountry());
                    return new LookupItem(c.getId(), c.getName() + " (" + c.getCode() + ")", c.getCode(), meta);
                }).toList();
        return LookupSupport.page(items, search, page, size);
    }
}
