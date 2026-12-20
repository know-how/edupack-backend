package com.edupack.parameters.country.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

//import static com.edupack.commons.validations.Validations.validate;

@Service
public class CountryServiceImpl extends DomainServiceImpl<Country, CreateCountryCommand, UpdateCountryCommand>
        implements CountryService {

    private final CountryDao countryDao;

    public CountryServiceImpl(CountryDao countryDao) {
        super(countryDao);
        this.countryDao = countryDao;
    }

    @Override
    @Transactional
    public Country create(CreateCountryCommand createDto) {

//        validate(createDto);

        val nameExist = countryDao.existsByName(createDto.getName());

        if (nameExist) {
            throw new InvalidRequestException("Country with name name already exists");
        }

        val country = Country.fromCommand(createDto);
        if (Boolean.TRUE.equals(country.getDefaultCountry())) {
            clearDefaultCountries(null);
        }
        if (country.getDefaultCountry() == null) {
            country.setDefaultCountry(false);
        }
        country.setDeleted(false);
        country.setActive(true);

        return repository.save(country);
    }

    @Override
    @Transactional
    public Country update(UpdateCountryCommand updateDto) {

//        validate(updateDto);

        val country = findById(updateDto.getId());

        countryDao.findByName(updateDto.getName())
                .filter(country1 -> country1.getId() != updateDto.getId())
                .ifPresent(country1 -> {
                    throw new InvalidRequestException("Name is already used by another country");
                });

        if (Boolean.TRUE.equals(updateDto.getDefaultCountry())) {
            clearDefaultCountries(country.getId());
        }
        country.update(updateDto);

        return repository.save(country);
    }

    @Override
    @Transactional
    public Country getDefaultCountry() {
        Optional<Country> explicitDefault = countryDao.findFirstByDefaultCountryTrueAndDeletedFalseOrderByIdAsc();
        if (explicitDefault.isPresent()) {
            return explicitDefault.get();
        }
        List<Country> countries = countryDao.findAll();
        Country fallback = countries.stream()
                .filter(c -> !c.isDeleted())
                .sorted(Comparator
                        .comparing((Country c) -> !Boolean.TRUE.equals(c.isActive()))
                        .thenComparing(c -> c.getId() == null ? Long.MAX_VALUE : c.getId()))
                .findFirst()
                .orElse(null);
        if (fallback == null) {
            return null;
        }
        fallback.setDefaultCountry(true);
        return repository.save(fallback);
    }

    @Override
    @Transactional
    public Country setDefaultCountry(Long id) {
        Country target = findById(id);
        if (target.isDeleted()) {
            throw new InvalidRequestException("Cannot set a deleted country as the default country");
        }
        clearDefaultCountries(target.getId());
        target.setDefaultCountry(true);
        return repository.save(target);
    }

    private void clearDefaultCountries(Long keepId) {
        List<Country> countries = countryDao.findAll();
        for (Country country : countries) {
            boolean shouldBeDefault = keepId != null && keepId.equals(country.getId());
            if (Boolean.TRUE.equals(country.getDefaultCountry()) != shouldBeDefault) {
                country.setDefaultCountry(shouldBeDefault);
                repository.save(country);
            }
        }
    }

    @Override
    protected Class<Country> getEntityClass() {
        return Country.class;
    }
}
