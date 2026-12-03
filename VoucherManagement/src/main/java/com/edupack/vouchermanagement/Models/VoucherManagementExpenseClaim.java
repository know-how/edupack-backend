package com.edupack.vouchermanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.vouchermanagement.Models
 * @DATE : 06/29/2025
 */
@Entity
@Table(name = "expense_claims")
@DiscriminatorValue("EXPENSE")
@Getter
@Setter
public class VoucherManagementExpenseClaim extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claimed_by_staff_id", nullable = false)
    private HumanResourceEmployee claimedBy;

    @Temporal(TemporalType.DATE)
    private Date periodFrom;
    @Temporal(TemporalType.DATE)
    private Date periodTo;

    @OneToMany(mappedBy = "expenseClaim", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<VoucherManagementExpenseClaimItem> items = new HashSet<>();

}
