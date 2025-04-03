package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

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
 