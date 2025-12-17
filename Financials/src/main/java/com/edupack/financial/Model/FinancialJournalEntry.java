package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Set;
import java.util.HashSet;

import java.time.LocalDate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 12/11/2022
 */
@Entity
@Getter
@Setter
public class FinancialJournalEntry extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String entryNumber; // Auto-generated or sequential

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private LocalDate entryDate;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status; // DRAFT, PENDING_APPROVAL, APPROVED, POSTED, REVERSED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiscal_year_id", nullable = false)
    private FinancialFiscalYear fiscalYear;

    // Source document reference (polymorphic association - common challenge in real
    // systems)
    // Could be a separate table or a generic string + ID for simplicity here.
    @Column(name = "source_document_type")
    private String sourceDocumentType; // e.g., "INVOICE", "RECEIPT", "PAYMENT_VOUCHER", "PURCHASE_ORDER"
    @Column(name = "source_document_id")
    private Long sourceDocumentId;

    @OneToMany(mappedBy = "journalEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<FinancialJournalEntryLine> lines = new HashSet<>();
}
