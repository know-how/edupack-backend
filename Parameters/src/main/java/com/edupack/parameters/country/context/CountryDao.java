package com.edupack.parameters.country.context;

import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface CountryDao extends BaseDao<Country> {

    boolean existsByName(String name);

    Optional<Country> findByName(String name);

    Optional<Country> findFirstByDefaultCountryTrueAndDeletedFalseOrderByIdAsc();

    List<Country> findByDefaultCountryTrueAndDeletedFalse();

}
