package com.edupack.billing.Repositories;

import com.edupack.billing.Model.DebitNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DebitNoteRepository extends JpaRepository<DebitNote, Long> {

    Optional<DebitNote> findByDebitNoteNumber(String debitNoteNumber);

    long countByStatus(String status);
}
