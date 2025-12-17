package com.edupack.receipting.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.paymentMethod.Models.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;

import com.edupack.receipting.services.commands.CreateReceipt;
import com.edupack.parameters.currency.context.Models.Money;
import com.edupack.parameters.paymentMethod.Models.PaymentMethod;
import com.edupack.financial.Model.FinancialJournalEntry;
import com.edupack.commons.enums.DocumentStatus;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.receipting.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class ReceiptingReceipt extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String receiptNumber;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private LocalDate receiptDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private AdmissionStudent student; // For student payments

    @Column(length = 255)
    private String payerName; // If not a registered student (e.g., parent, external client)

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "received_amount", precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "received_currency"))
    })
    private Money receivedAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    private PaymentMethod paymentMethod;

    private String paymentReference; // Cheque number, transaction ID, etc.

    @Column(nullable = false)
    private String bankDepositAccount; // The university's bank account where money was deposited

    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status; // GENERATED, POSTED, CANCELLED, REFUNDED

    @Temporal(TemporalType.TIMESTAMP)
    @Column(updatable = false)
    private LocalDate createdAt;

    // Financial impact: automatically generates a Journal Entry
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id")
    private FinancialJournalEntry journalEntry;

    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ReceiptingPaymentAllocation> allocations = new HashSet<>(); // How this payment was applied to
                                                                            // bills/installments

    public static ReceiptingReceipt fromCommand(CreateReceipt command) {
        ReceiptingReceipt receipt = new ReceiptingReceipt();
        receipt.setReceiptNumber(command.getReceiptNumber());
        receipt.setReceiptDate(command.getReceiptDate());
        receipt.setPayerName(command.getPayerName());
        receipt.setPaymentReference(command.getPaymentReference());
        receipt.setBankDepositAccount(command.getBankDepositAccount());
        receipt.setRemarks(command.getRemarks());

        if (command.getAmount() != null) {
            receipt.setReceivedAmount(
                    new Money(java.math.BigDecimal.valueOf(command.getAmount()), command.getCurrency()));
        }

        return receipt;
    }

    public void update(CreateReceipt command) {
        this.setReceiptNumber(command.getReceiptNumber());
        this.setReceiptDate(command.getReceiptDate());
        this.setPayerName(command.getPayerName());
        this.setPaymentReference(command.getPaymentReference());
        this.setBankDepositAccount(command.getBankDepositAccount());
        this.setRemarks(command.getRemarks());

        if (command.getAmount() != null) {
            this.setReceivedAmount(new Money(java.math.BigDecimal.valueOf(command.getAmount()), command.getCurrency()));
        }
    }
}