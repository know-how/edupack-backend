package com.edupack.parameters.currency.context.exchange;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(
        name = "currency_exchange_rate",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_currency_exchange_rate_date",
                columnNames = {"currency_id", "effective_date"}
        )
)
public class CurrencyExchangeRate extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "currency_id", nullable = false)
    private SystemCurrency currency;

    @Column(name = "base_currency_code", nullable = false, length = 8)
    private String baseCurrencyCode;

    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal rate;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "version_label", length = 32)
    private String versionLabel;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(length = 500)
    private String notes;
}
