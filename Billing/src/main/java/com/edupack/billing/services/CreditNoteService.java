package com.edupack.billing.services;

import com.edupack.billing.Model.CreditNote;
import com.edupack.billing.services.commands.CreateCreditNoteCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CreditNoteService {

    CreditNote create(CreateCreditNoteCommand command);

    CreditNote approve(Long id, Long approvedBy);

    /** Posts the credit note journal (DR revenue, CR AR) via PostingService. */
    CreditNote post(Long id);

    CreditNote findById(Long id);

    Page<CreditNote> findAll(Pageable pageable);

    void softDelete(Long id);
}
