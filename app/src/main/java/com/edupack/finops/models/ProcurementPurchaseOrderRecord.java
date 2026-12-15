package com.edupack.finops.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "procurement_purchase_order_record")
public class ProcurementPurchaseOrderRecord extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String orderNumber;

    @Column(nullable = false, length = 160)
    private String supplier;

    @Column(precision = 19, scale = 4)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, length = 32)
    private String status = "DRAFT";

    private LocalDate orderDate;
}
