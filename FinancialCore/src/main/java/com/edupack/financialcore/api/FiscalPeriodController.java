package com.edupack.financialcore.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.FiscalPeriod;
import com.edupack.financialcore.Repositories.FiscalPeriodRepository;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@Tag(name = "Finance Accounting Periods")
@RequestMapping("/v1/finance/fiscal-periods")
@RequiredArgsConstructor
public class FiscalPeriodController {

    private static final Set<String> STATUSES = Set.of("OPEN", "CLOSED");

    private final FiscalPeriodRepository repository;
    private final FiscalYearRepository fiscalYearRepository;

    @GetMapping
    @Operation(summary = "List accounting periods")
    public List<FiscalPeriod> list(@RequestParam(required = false) Long fiscalYearId) {
        if (fiscalYearId != null) {
            return repository.findByFiscalYearIdAndDeletedFalseOrderByStartDateAsc(fiscalYearId);
        }
        return repository.findByDeletedFalseOrderByStartDateDesc();
    }

    @GetMapping("/{id}")
    public FiscalPeriod get(@PathVariable Long id) {
        return require(id);
    }

    @PostMapping
    public ResponseEntity<FiscalPeriod> create(@RequestBody FiscalPeriod input) {
        if (input == null) {
            throw new InvalidRequestException("Accounting period payload is required");
        }
        validate(input, null);
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        if (!StringUtils.hasText(input.getStatus())) {
            input.setStatus("OPEN");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(input));
    }

    @PutMapping("/{id}")
    public FiscalPeriod update(@PathVariable Long id, @RequestBody FiscalPeriod input) {
        FiscalPeriod existing = require(id);
        if (input == null) {
            throw new InvalidRequestException("Accounting period payload is required");
        }
        validate(input, id);
        existing.setFiscalYearId(input.getFiscalYearId());
        existing.setName(input.getName().trim());
        existing.setStartDate(input.getStartDate());
        existing.setEndDate(input.getEndDate());
        existing.setStatus(input.getStatus().trim().toUpperCase(Locale.ROOT));
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        FiscalPeriod period = require(id);
        period.setDeleted(true);
        period.setActive(false);
        repository.save(period);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/close")
    public FiscalPeriod close(@PathVariable Long id) {
        FiscalPeriod period = require(id);
        period.setStatus("CLOSED");
        period.setLockedDate(LocalDateTime.now());
        return repository.save(period);
    }

    @PostMapping("/{id}/reopen")
    public FiscalPeriod reopen(@PathVariable Long id) {
        FiscalPeriod period = require(id);
        period.setStatus("OPEN");
        period.setLockedBy(null);
        period.setLockedDate(null);
        return repository.save(period);
    }

    private void validate(FiscalPeriod period, Long currentId) {
        if (period.getFiscalYearId() == null) {
            throw new InvalidRequestException("Fiscal year is required");
        }
        if (fiscalYearRepository.findByIdAndDeletedFalse(period.getFiscalYearId()).isEmpty()) {
            throw new RecordNotFoundException("Fiscal year not found: " + period.getFiscalYearId());
        }
        if (!StringUtils.hasText(period.getName())) {
            throw new InvalidRequestException("Period name is required");
        }
        if (period.getStartDate() == null || period.getEndDate() == null) {
            throw new InvalidRequestException("Period start and end dates are required");
        }
        if (period.getEndDate().isBefore(period.getStartDate())) {
            throw new InvalidRequestException("Period end date cannot be before start date");
        }
        if (!StringUtils.hasText(period.getStatus())) {
            period.setStatus("OPEN");
        }
        String status = period.getStatus().trim().toUpperCase(Locale.ROOT);
        if (!STATUSES.contains(status)) {
            throw new InvalidRequestException("Period status must be OPEN or CLOSED");
        }
        period.setStatus(status);
        period.setName(period.getName().trim());
        boolean duplicate = repository.findByFiscalYearIdAndDeletedFalseOrderByStartDateAsc(period.getFiscalYearId())
                .stream()
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(period.getName()));
        if (duplicate) {
            throw new InvalidRequestException("A period named " + period.getName() + " already exists for this fiscal year");
        }
    }

    private FiscalPeriod require(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Accounting period not found: " + id));
    }
}
