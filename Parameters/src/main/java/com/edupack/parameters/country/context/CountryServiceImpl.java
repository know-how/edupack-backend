package com.edupack.parameters.country.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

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
    public Country create(CreateCountryCommand createDto) {

//        validate(createDto);

        val nameExist = countryDao.existsByName(createDto.getName());

        if (nameExist) {
            throw new InvalidRequestException("Country with name name already exists");
        }

        val country = Country.fromCommand(createDto);

        return repository.save(country);
    }

    @Override
    public Country update(UpdateCountryCommand updateDto) {

//        validate(updateDto);

        val country = findById(updateDto.getId());

        countryDao.findByName(updateDto.getName())
                .filter(country1 -> country1.getId() != updateDto.getId())
                .ifPresent(country1 -> {
                    throw new InvalidRequestException("Name is already used by another country");
                });

        country.update(updateDto);

        return repository.save(country);
    }

    @Override
    protected Class<Country> getEntityClass() {
        return Country.class;
    }
}
