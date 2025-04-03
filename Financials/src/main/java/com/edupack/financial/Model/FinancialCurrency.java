package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 24/7/2023
 */
@Entity
@Getter
@Setter
public class FinancialCurrency extends BaseEntity {
    /* Created by knowhow on 24/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique =true)
    private String title;

    @Column(unique =true)
    private String code;

    private Double rate; //converted to USD

    private Boolean status;

    private Boolean isDefault;
}
 