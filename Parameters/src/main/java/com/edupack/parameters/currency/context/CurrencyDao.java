package com.edupack.parameters.currency.context;

import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.Optional;

public interface CurrencyDao extends BaseDao<Currency> {

    Optional<Currency> findByCode(String code);

    Optional<Currency> findByName(String name);

    Collection<Currency> findAllByCodeIn(Collection<String> codes);

    Optional<Currency> findByDefaultCurrencyTrue();

    boolean existsByCode(String code);

    boolean existsByName(String name);

    Collection<Currency> findByActiveIsTrue();

    Page<Currency> findByActiveIsTrue(Pageable pageable);

    boolean existsByNameAndIdIsNot(String name, Long id);

    boolean existsByCodeAndIdIsNot(String code, Long id);

    boolean existsByDefaultCurrencyIsTrueAndIdIsNot(Long id);

    boolean existsByDefaultCurrencyIsTrue();

}
