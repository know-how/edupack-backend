package com.edupack.omnichannel.sms.charges.context;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.parameters.currency.context.Currency;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Entity
@Table(name = "sms_charges")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class SMSCharge extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private double amount;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JsonIgnore
    private Currency currency;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SMSCharge smsCharge = (SMSCharge) o;
        return id == smsCharge.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
