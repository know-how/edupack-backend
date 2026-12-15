package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "finance_category_class")
@Data
@EqualsAndHashCode(callSuper = true)
public class AccountingCategoryClass extends BaseEntity {

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "reporting_order", nullable = false)
    private Integer reportingOrder = 0;

    @Column(name = "is_debit", nullable = false)
    private boolean debit = true;

    @Column(name = "is_system", nullable = false)
    private boolean system = false;

    @Column(length = 32)
    private String type;
}
