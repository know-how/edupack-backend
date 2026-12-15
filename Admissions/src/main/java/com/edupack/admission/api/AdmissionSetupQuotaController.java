package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Models.AdmissionProgramQuota;
import com.edupack.admission.Models.AdmissionSession;
import com.edupack.admission.Repositories.AdmissionProgramQuotaRepository;
import com.edupack.admission.Repositories.AdmissionProgramRepository;
import com.edupack.admission.Repositories.AdmissionSessionRepository;
import com.edupack.admission.services.commands.CreateProgramQuota;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions/setup/quotas")
@RequiredArgsConstructor
public class AdmissionSetupQuotaController {

    private final AdmissionProgramQuotaRepository quotaRepository;
    private final AdmissionProgramRepository programRepository;
    private final AdmissionSessionRepository sessionRepository;

    @GetMapping("/all")
    public List<AdmissionProgramQuota> all() {
        return quotaRepository.findAllByDeletedIsFalseOrderByIdAsc();
    }

    @GetMapping("/by-program/{programId}")
    public List<AdmissionProgramQuota> byProgram(@PathVariable long programId) {
        return quotaRepository.findAllByDeletedIsFalseOrderByIdAsc().stream()
                .filter(quota -> quota.getProgram() != null && programId == quota.getProgram().getId())
                .toList();
    }

    @GetMapping
    public Page<AdmissionProgramQuota> page(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(required = false) String query) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, Sort.by("id").descending());
        return quotaRepository.search(query == null ? "" : query, pageable);
    }

    @PostMapping
    public AdmissionProgramQuota create(@RequestBody CreateProgramQuota command) {
        AdmissionProgramQuota quota = new AdmissionProgramQuota();
        apply(quota, command);
        return quotaRepository.save(quota);
    }

    @PutMapping("/{id}")
    public AdmissionProgramQuota update(@PathVariable long id, @RequestBody CreateProgramQuota command) {
        AdmissionProgramQuota quota = quotaRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Quota " + id + " does not exist"));
        apply(quota, command);
        return quotaRepository.save(quota);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id) {
        quotaRepository.deleteById(id);
    }

    private void apply(AdmissionProgramQuota quota, CreateProgramQuota command) {
        if (command.getProgramId() == null) {
            throw new InvalidRequestException("Program should be provided");
        }
        if (command.getSessionId() == null) {
            throw new InvalidRequestException("Session should be provided");
        }
        AdmissionProgram program = programRepository.findById(command.getProgramId())
                .orElseThrow(() -> new InvalidRequestException("Admission program " + command.getProgramId() + " does not exist"));
        AdmissionSession session = sessionRepository.findById(command.getSessionId())
                .orElseThrow(() -> new InvalidRequestException("Session " + command.getSessionId() + " does not exist"));

        quota.setProgram(program);
        quota.setSession(session);
        quota.setTotalSeats(command.getTotalSeats() == null ? 0 : command.getTotalSeats());
        quota.setReservedSeats(command.getReservedSeats() == null ? 0 : command.getReservedSeats());
        quota.setWaitlistLimit(command.getWaitlistLimit() == null ? 0 : command.getWaitlistLimit());
        quota.setCurrentAdmittedCount(command.getCurrentAdmittedCount() == null ? 0 : command.getCurrentAdmittedCount());
    }
}
