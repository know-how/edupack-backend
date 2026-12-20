package com.edupack.parameters.country.context;

import com.edupack.commons.service.DomainService;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public interface CountryService extends DomainService<Country, CreateCountryCommand, UpdateCountryCommand> {

    Country getDefaultCountry();

    Country setDefaultCountry(Long id);
}
