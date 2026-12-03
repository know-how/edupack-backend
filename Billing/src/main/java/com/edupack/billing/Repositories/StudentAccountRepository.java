package com.edupack.billing.Repositories;

import com.edupack.billing.Model.StudentAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentAccountRepository extends JpaRepository<StudentAccount, Long> {

    Optional<StudentAccount> findByAccountNumber(String accountNumber);

    Optional<StudentAccount> findByStudentId(Long studentId);

    boolean existsByStudentId(Long studentId);

    long countByStatus(String status);
}
