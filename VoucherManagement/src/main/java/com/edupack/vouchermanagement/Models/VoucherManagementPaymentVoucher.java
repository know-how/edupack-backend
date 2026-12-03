package com.edupack.vouchermanagement.Models;

import com.edupack.commons.enums.DocumentStatus;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.supplier.Models.Supplier;
import com.edupack.usermanager.user.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.vouchermanagement.Models
 * @DATE : 06/29/2025
 */
@Entity
@Getter
@Setter
public class VoucherManagementPaymentVoucher extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    private Supplier payeeSupplier; // Can be a supplier

    @ManyToOne(fetch = FetchType.LAZY)
    private User payeeStaff; // Can be a staff member (e.g., for expense reimbursement)

    @Column(length = 255)
    private String payeeOther; // For ad-hoc payments to non-registered entities

    @Column(nullable = false)
    private String bankAccountName; // Beneficiary bank account name
    @Column(nullable = false)
    private String bankAccountNumber; // Beneficiary bank account number
    private String bankName;
    private String bankSwiftCode;

    // Link to SupplierInvoice (for invoice payments)
    // @ManyToOne(fetch = FetchType.LAZY)
    // private SupplierInvoice supplierInvoice; // Payment for a specific supplier
    // invoice

    // @OneToOne(mappedBy = "paymentVoucher", fetch = FetchType.LAZY)
    // private Payment linkedPayment; // Actual payment record from
    // Receipting/Invoice module

    // Link to JournalEntry (if voucher is posted to GL)
    // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // @JoinColumn(name = "journal_entry_id")
    // private JournalEntry journalEntry; // When voucher is posted, a JE is created

    // Common attributes for all vouchers
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "total_amount", precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "total_currency"))
    })
    // private Money totalAmount;

    @Column(unique = true, nullable = false)
    private String voucherNumber;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private LocalDate voucherDate;

    @Column(nullable = false)
    private String narration;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status; // DRAFT, PENDING_APPROVAL, APPROVED, POSTED, REJECTED, CANCELLED

    // Link to JournalEntry (if voucher is posted to GL)
    // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // @JoinColumn(name = "journal_entry_id")
    // private FinancialJournalEntry journalEntry; // When voucher is posted, a JE
    // is created

    // Common attributes for all vouchers
    // @Embedded
    // @AttributeOverrides({
    // @AttributeOverride(name = "amount", column = @Column(name = "total_amount",
    // precision = 19, scale = 4)),
    // @AttributeOverride(name = "currency", column = @Column(name =
    // "total_currency"))
    // })
    // private Money totalAmount;

}
