package com.edupack.billing.services.serviceImpl;

import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.billing.services.StudentAccountService;
import com.edupack.billing.services.commands.CreateStudentAccountCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@AllArgsConstructor
public class StudentAccountServiceImpl implements StudentAccountService {

    private final StudentAccountRepository repository;

    @Override
    @Transactional
    public StudentAccount create(CreateStudentAccountCommand command) {
        if (command == null || command.getStudentId() == null) {
            throw new InvalidRequestException("Student is required to open an account");
        }
        if (repository.existsByStudentId(command.getStudentId())) {
            throw new InvalidRequestException("A student account already exists for student " + command.getStudentId());
        }
        StudentAccount account = new StudentAccount();
        account.setAccountNumber(generateAccountNumber());
        account.setStudentId(command.getStudentId());
        account.setCampusId(command.getCampusId());
        account.setCurrency(command.getCurrency() == null ? "USD" : command.getCurrency());
        account.setStatus("ACTIVE");
        account.setCreditLimit(command.getCreditLimit());
        return repository.save(account);
    }

    @Override
    @Transactional
    public StudentAccount update(Long id, CreateStudentAccountCommand command) {
        StudentAccount account = findById(id);
        if (command == null) {
            throw new InvalidRequestException("Update payload is required");
        }
        if (command.getCurrency() != null) {
            account.setCurrency(command.getCurrency());
        }
        if (command.getCampusId() != null) {
            account.setCampusId(command.getCampusId());
        }
        if (command.getCreditLimit() != null) {
            account.setCreditLimit(command.getCreditLimit());
        }
        return repository.save(account);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentAccount findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Student account not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentAccount findByStudentId(Long studentId) {
        return repository.findByStudentId(studentId)
                .orElseThrow(() -> new RecordNotFoundException("No student account for student " + studentId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentAccount> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        StudentAccount account = findById(id);
        account.setDeleted(true);
        account.setActive(false);
        repository.save(account);
    }

    private String generateAccountNumber() {
        String stamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long next = repository.count() + 1;
        return "SA-" + stamp + "-" + String.format("%05d", next);
    }
}
