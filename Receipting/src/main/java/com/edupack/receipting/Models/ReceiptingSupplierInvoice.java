package com.edupack.receipting.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import com.edupack.receipting.services.commands.CreateSupplierInvoice;
import com.edupack.parameters.currency.context.Models.Money;
import com.edupack.supplier.Models.Supplier;
import com.edupack.financial.Model.FinancialJournalEntry;
import com.edupack.commons.enums.DocumentStatus;

import java.time.LocalDate;
import java.util.Set;
import java.util.HashSet;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.receipting.Models
 * @DATE : 06/29/2025
 */
@Entity
@Getter
@Setter
public class ReceiptingSupplierInvoice extends BaseEntity {
        @Column(unique = true, nullable = false)
        private String invoiceNumber; // Supplier's invoice number

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "supplier_id", nullable = false)
        private Supplier supplier;

        @Temporal(TemporalType.DATE)
        @Column(nullable = false)
        private LocalDate invoiceDate;

        @Temporal(TemporalType.DATE)
        @Column(nullable = false)
        private LocalDate dueDate;

        @Embedded
        @AttributeOverrides({
                        @AttributeOverride(name = "amount", column = @Column(name = "total_invoice_amount", precision = 19, scale = 4)),
                        @AttributeOverride(name = "currency", column = @Column(name = "total_invoice_currency"))
        })
        private Money totalInvoiceAmount;

        @Embedded
        @AttributeOverrides({
                        @AttributeOverride(name = "amount", column = @Column(name = "amount_paid", precision = 19, scale = 4)),
                        @AttributeOverride(name = "currency", column = @Column(name = "amount_paid_currency"))
        })
        private Money amountPaid; // Tracks payments made against this invoice

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private DocumentStatus status; // RECEIVED, PENDING_APPROVAL, APPROVED, PAID, PARTIALLY_PAID, OVERDUE,
                                       // CANCELLED

        private String remarks;

        // Link to GoodsReceipt (Many-to-Many if one invoice covers multiple GRNs,
        // One-to-Many if one GRN has one invoice)
        // For simplicity, let's keep it ManyToOne from GoodsReceipt to SupplierInvoice
        // for now, assuming one GRN is typically invoiced once.
        // If one invoice covers multiple goods receipts, it would be a @ManyToMany or a
        // separate join table.
        /*
         * @ManyToMany
         * 
         * @JoinTable(
         * name = "supplier_invoice_goods_receipt",
         * joinColumns = @JoinColumn(name = "supplier_invoice_id"),
         * inverseJoinColumns = @JoinColumn(name = "goods_receipt_id")
         * )
         * private Set<GoodsReceipt> goodsReceipts = new HashSet<>();
         */

        @OneToMany(mappedBy = "supplierInvoice", cascade = CascadeType.ALL, orphanRemoval = true)
        private Set<ReceiptingSupplierInvoiceLineItem> lineItems = new HashSet<>();

        // Financial impact: automatically generates a Journal Entry for Accounts
        // Payable
        @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
        @JoinColumn(name = "journal_entry_id")
        private FinancialJournalEntry journalEntry;

        public static ReceiptingSupplierInvoice fromCommand(CreateSupplierInvoice command) {
                ReceiptingSupplierInvoice invoice = new ReceiptingSupplierInvoice();
                invoice.setInvoiceNumber(command.getInvoiceNumber());
                invoice.setInvoiceDate(command.getInvoiceDate());
                invoice.setDueDate(command.getDueDate());
                invoice.setRemarks(command.getRemarks());

                if (command.getTotalAmount() != null) {
                        invoice.setTotalInvoiceAmount(new Money(java.math.BigDecimal.valueOf(command.getTotalAmount()),
                                        command.getCurrency()));
                }

                // Status default
                if (invoice.getStatus() == null) {
                        invoice.setStatus(DocumentStatus.RECEIVED);
                }

                return invoice;
        }

        public void update(CreateSupplierInvoice command) {
                this.setInvoiceNumber(command.getInvoiceNumber());
                this.setInvoiceDate(command.getInvoiceDate());
                this.setDueDate(command.getDueDate());
                this.setRemarks(command.getRemarks());

                if (command.getTotalAmount() != null) {
                        this.setTotalInvoiceAmount(new Money(java.math.BigDecimal.valueOf(command.getTotalAmount()),
                                        command.getCurrency()));
                }
        }
}
