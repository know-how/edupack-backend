package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.feesmanagement.Models.FeeWaiver;
import com.edupack.feesmanagement.Repositories.FeeStructureItemRepository;
import com.edupack.feesmanagement.Repositories.FeeWaiverRepository;
import com.edupack.feesmanagement.services.FeeWaiverService;
import com.edupack.feesmanagement.services.commands.FeeFeatureCommands;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FeeWaiverServiceImpl implements FeeWaiverService {
    private static final Set<String> STATUSES = Set.of("PENDING", "APPROVED", "REJECTED", "CANCELLED");

    private final FeeWaiverRepository repository;
    private final AdmissionStudentRepository studentRepository;
    private final FeeStructureItemRepository feeStructureItemRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<FeeWaiver> findAll() {
        return repository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeeWaiver> findByStudent(Long studentId) {
        return repository.findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(studentId);
    }

    @Override
    @Transactional
    public FeeWaiver create(FeeFeatureCommands.CreateFeeWaiver command) {
        if (command == null || command.getStudentId() == null) throw new InvalidRequestException("Student is required");
        if (command.getFeeStructureItemId() == null) throw new InvalidRequestException("Fee structure item is required");
        if (command.getAmount() == null || command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Waiver amount must be greater than zero");
        }
        var student = studentRepository.findById(command.getStudentId())
                .filter(s -> !s.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Student not found: " + command.getStudentId()));
        var item = feeStructureItemRepository.findById(command.getFeeStructureItemId())
                .filter(i -> !i.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Fee structure item not found: " + command.getFeeStructureItemId()));
        if (item.getAmount() != null && command.getAmount().compareTo(item.getAmount()) > 0) {
            throw new InvalidRequestException("Waiver amount cannot exceed the fee structure item amount (" + item.getAmount() + ")");
        }
        FeeWaiver waiver = new FeeWaiver();
        waiver.setStudent(student);
        waiver.setFeeStructureItem(item);
        waiver.setAmount(command.getAmount());
        waiver.setReason(command.getReason());
        waiver.setStatus("PENDING");
        waiver.setDeleted(false);
        waiver.setActive(true);
        return repository.save(waiver);
    }

    @Override
    @Transactional
    public FeeWaiver setStatus(Long id, String status, String username) {
        FeeWaiver waiver = repository.findById(id)
                .filter(w -> !w.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Fee waiver not found: " + id));
        String next = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!STATUSES.contains(next)) throw new InvalidRequestException("Unknown fee waiver status: " + status);
        waiver.setStatus(next);
        if ("APPROVED".equals(next) || "REJECTED".equals(next)) {
            User user = username == null ? null : userRepository.findByUsername(username).orElse(null);
            waiver.setApprovedBy(user);
            waiver.setApprovedAt(LocalDateTime.now());
        }
        return repository.save(waiver);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        FeeWaiver waiver = repository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Fee waiver not found: " + id));
        waiver.setDeleted(true);
        waiver.setActive(false);
        repository.save(waiver);
    }
}
