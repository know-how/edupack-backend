package com.edupack.billing.Repositories;

import com.edupack.billing.Model.CreditNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CreditNoteRepository extends JpaRepository<CreditNote, Long> {

    Optional<CreditNote> findByCreditNoteNumber(String creditNoteNumber);

    long countByStatus(String status);
}
