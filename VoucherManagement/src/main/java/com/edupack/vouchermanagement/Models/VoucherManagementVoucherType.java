package com.edupack.vouchermanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.vouchermanagement.Models
 * @DATE : 06/29/2025
 */
@Entity
@Getter
@Setter
public class VoucherManagementVoucherType extends BaseEntity {
    @Column(unique = true, nullable = false)
    private String code; // e.g., "EXP", "PAY", "JV"

    @Column(nullable = false)
    private String name; // e.g., "Expense Voucher", "Payment Voucher", "Journal Voucher"

    private String description;
}
