package com.edupack.parameters.country.context;

import com.edupack.commons.jpa.BaseDao;

import java.util.Optional;

interface CountryDao extends BaseDao<Country> {

    boolean existsByName(String name);

    Optional<Country> findByName(String name);

}
