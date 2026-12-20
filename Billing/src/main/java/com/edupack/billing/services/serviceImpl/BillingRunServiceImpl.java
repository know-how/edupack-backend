package com.edupack.billing.services.serviceImpl;

import com.edupack.billing.Model.BillingRun;
import com.edupack.billing.Repositories.BillingRunRepository;
import com.edupack.billing.Repositories.InvoiceRepository;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.billing.services.BillingRunService;
import com.edupack.billing.services.InvoiceService;
import com.edupack.billing.services.commands.CreateBillingRunCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@AllArgsConstructor
@Slf4j
public class BillingRunServiceImpl implements BillingRunService {

    private final BillingRunRepository repository;
    private final StudentAccountRepository studentAccountRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;
    private final FeeBillingService feeBillingService;

    @Override
    @Transactional
    public BillingRun create(CreateBillingRunCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Billing run payload is required");
        }
        if (isBlank(command.getRunName())) {
            throw new InvalidRequestException("Billing run name is required");
        }
        if (command.getFiscalYearId() == null) {
            throw new InvalidRequestException("Fiscal year is required for a billing run");
        }
        BillingRun run = new BillingRun();
        run.setRunNumber(generateRunNumber());
        run.setRunName(command.getRunName());
        run.setRunType(command.getRunType() == null ? "ALL" : command.getRunType());
        run.setStatus("DRAFT");
        run.setFiscalYearId(command.getFiscalYearId());
        run.setAcademicYearId(command.getAcademicYearId());
        run.setProgramId(command.getProgramId());
        run.setRunDate(command.getRunDate() == null ? LocalDate.now() : command.getRunDate());
        run.setOperatorId(command.getOperatorId());
        run.setParametersJson(command.getParametersJson() == null ? new HashMap<>() : command.getParametersJson());
        return repository.save(run);
    }

    @Override
    @Transactional(readOnly = true)
    public BillingRun findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Billing run not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BillingRun> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    @Transactional
    public BillingRun execute(Long id) {
        BillingRun run = findById(id);
        if (!"DRAFT".equals(run.getStatus())) {
            throw new InvalidRequestException("Only DRAFT billing runs can be executed (status: " + run.getStatus() + ")");
        }
        run.setStatus("RUNNING");
        repository.save(run);

        int generated = 0;
        int failed = 0;
        int skipped = 0;
        try {
            for (var account : studentAccountRepository.findAll()) {
                if (!account.isActive() || account.isDeleted()) {
                    continue;
                }
                FeeBillingService.PreparedInvoice prepared = feeBillingService.prepare(account,
                        run.getFiscalYearId(), run.getRunDate(), run.getProgramId(), run.getAcademicYearId());
                if (!prepared.isBillable()) {
                    skipped++;
                    log.info("Billing run {} skipped student account {}: {}", run.getRunNumber(), account.getId(),
                            prepared.getSkipReason() == null ? "zero total" : prepared.getSkipReason());
                    continue;
                }
                var invoice = prepared.toCommand(account.getId(), run.getFiscalYearId(), run.getId(),
                        run.getRunDate(), run.getRunDate().plusDays(30), run.getOperatorId());
                var created = invoiceService.create(invoice);
                if (created.getTotalAmount() == null || created.getTotalAmount().signum() <= 0) {
                    skipped++;
                    log.warn("Billing run {} skipped student account {} (zero total)", run.getRunNumber(), account.getId());
                    continue;
                }
                invoiceService.issue(created.getId(), run.getOperatorId());
                generated++;
            }
        } finally {
            Map<String, Object> summary = new HashMap<>();
            summary.put("accounts", studentAccountRepository.count());
            summary.put("generated", generated);
            summary.put("skipped", skipped);
            summary.put("failed", failed);
            run.setSummaryJson(summary);
            run.setStatus(failed > 0 && generated > 0 ? "PARTIAL" : (generated > 0 ? "COMPLETED" : "FAILED"));
            repository.save(run);
        }
        return run;
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        BillingRun run = findById(id);
        run.setDeleted(true);
        run.setActive(false);
        repository.save(run);
    }

    private String generateRunNumber() {
        String stamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long next = repository.count() + 1;
        return "BR-" + stamp + "-" + String.format("%05d", next);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
