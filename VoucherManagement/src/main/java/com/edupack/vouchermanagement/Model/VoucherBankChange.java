package com.edupack.vouchermanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "voucher_bank_change")
@Getter
@Setter
public class VoucherBankChange extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "voucher_id", nullable = false)
    private Voucher voucher;

    @Column(name = "old_account", length = 64)
    private String oldAccount;

    @Column(name = "new_account", length = 64)
    private String newAccount;

    @Column(name = "requested_by", length = 120)
    private String requestedBy;

    @Column(name = "status", length = 32)
    private String status = "PENDING";

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "approved_by", length = 120)
    private String approvedBy;
}
