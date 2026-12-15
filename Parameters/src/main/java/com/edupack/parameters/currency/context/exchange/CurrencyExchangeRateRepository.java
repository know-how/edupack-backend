package com.edupack.parameters.currency.context.exchange;

import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CurrencyExchangeRateRepository extends BaseDao<CurrencyExchangeRate> {

    List<CurrencyExchangeRate> findByCurrency_IdAndDeletedFalseOrderByEffectiveDateDesc(Long currencyId);

    Optional<CurrencyExchangeRate> findByCurrency_IdAndDeletedFalseAndEffectiveDate(Long currencyId, LocalDate effectiveDate);

    Optional<CurrencyExchangeRate> findFirstByCurrency_IdAndDeletedFalseAndEffectiveDateLessThanEqualOrderByEffectiveDateDesc(
            Long currencyId, LocalDate effectiveDate);

    Optional<CurrencyExchangeRate> findFirstByCurrency_IdAndDeletedFalseOrderByEffectiveDateDesc(Long currencyId);

    long countByCurrency_IdAndDeletedFalse(Long currencyId);
}
