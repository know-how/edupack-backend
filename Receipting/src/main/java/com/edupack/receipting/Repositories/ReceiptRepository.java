package com.edupack.receipting.Repositories;

import com.edupack.receipting.Models.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {

    Optional<Receipt> findByReceiptNumber(String receiptNumber);

    long countByStatus(String status);

    long countByStudentAccountId(Long studentAccountId);
}
