package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 12/11/2022
 */
@Entity
@Getter
@Setter
public class FinancialCategory extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

//    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
//    private List<FinancialTransaction> transactions;
}
 