package com.edupack.admission.Models;

import com.edupack.commons.jpa.BaseEntity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Models
 * @Date 8/11/2022
 */


@Entity
public class PaymentPlan extends BaseEntity {
    /* Created by knowhow on 8/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;


}
 