package com.edupack.billing.services;

import com.edupack.billing.Model.BillingRun;
import com.edupack.billing.services.commands.CreateBillingRunCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BillingRunService {

    BillingRun create(CreateBillingRunCommand command);

    BillingRun findById(Long id);

    Page<BillingRun> findAll(Pageable pageable);

    /**
     * Executes a DRAFT billing run: generates one invoice per ACTIVE student
     * account, then issues every generated invoice (posting its journal through
     * PostingService). Marks the run COMPLETED (or PARTIAL on failure).
     */
    BillingRun execute(Long id);

    void softDelete(Long id);
}
