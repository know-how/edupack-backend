package com.edupack.billing.services;

import com.edupack.billing.Model.DebitNote;
import com.edupack.billing.services.commands.CreateDebitNoteCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DebitNoteService {

    DebitNote create(CreateDebitNoteCommand command);

    DebitNote approve(Long id, Long approvedBy);

    /** Posts the debit note journal (DR AR, CR revenue) via PostingService. */
    DebitNote post(Long id);

    DebitNote findById(Long id);

    Page<DebitNote> findAll(Pageable pageable);

    void softDelete(Long id);
}
