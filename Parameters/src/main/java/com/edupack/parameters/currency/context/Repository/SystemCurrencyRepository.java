package com.edupack.parameters.currency.context.Repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.Optional;

public interface SystemCurrencyRepository extends BaseDao<SystemCurrency> {

    Optional<SystemCurrency> findByCode(String code);

    Optional<SystemCurrency> findByName(String name);

    Collection<SystemCurrency> findAllByCodeIn(Collection<String> codes);

    Optional<SystemCurrency> findByDefaultCurrencyTrue();

    boolean existsByCode(String code);

    boolean existsByName(String name);

    Collection<SystemCurrency> findByActiveIsTrue();

    Page<SystemCurrency> findByActiveIsTrue(Pageable pageable);

    boolean existsByNameAndIdIsNot(String name, Long id);

    boolean existsByCodeAndIdIsNot(String code, Long id);

    boolean existsByDefaultCurrencyIsTrueAndIdIsNot(Long id);

    boolean existsByDefaultCurrencyIsTrue();

}
