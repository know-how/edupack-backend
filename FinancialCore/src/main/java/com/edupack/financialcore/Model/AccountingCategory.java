package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "finance_account_category")
@Data
@EqualsAndHashCode(callSuper = true)
public class AccountingCategory extends BaseEntity {

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "financial_category_sub_class_id", nullable = false)
    private Long categorySubClassId;

    @Column(name = "reporting_order", length = 20)
    private String reportingOrder;
}
