package com.edupack.financial.Model;

import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 25/7/2023
 */
@Entity
@Getter
@Setter
public class FinancialTarrif extends BaseEntity {
    /* Created by knowhow on 25/7/2023 */
    @Id
    @GeneratedValue
    private Long id;

    @Column
    private String name;

    private Double fee;
}
 