package com.edupack.paymentplan.Models;

import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.paymentplan.Models
 * @Date 22/7/2023
 */
@Getter
@Setter
@Entity
public class PaymentPlanHistory extends BaseEntity {
    /* Created by knowhow on 22/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
 