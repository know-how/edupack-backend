package com.edupack.billing.Repositories;

import com.edupack.billing.Model.BillingRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BillingRunRepository extends JpaRepository<BillingRun, Long> {

    Optional<BillingRun> findByRunNumber(String runNumber);

    long countByStatus(String status);
}
