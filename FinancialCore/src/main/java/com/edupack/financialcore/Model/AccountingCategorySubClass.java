package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "finance_category_sub_class")
@Data
@EqualsAndHashCode(callSuper = true)
public class AccountingCategorySubClass extends BaseEntity {

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "financial_category_class_id", nullable = false)
    private Long categoryClassId;
}
