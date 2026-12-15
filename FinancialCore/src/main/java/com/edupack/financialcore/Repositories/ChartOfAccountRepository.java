package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.ChartOfAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChartOfAccountRepository extends JpaRepository<ChartOfAccount, Long> {

    List<ChartOfAccount> findByDeletedFalseOrderByAccountNumberAsc();

    Optional<ChartOfAccount> findByIdAndDeletedFalse(Long id);

    Optional<ChartOfAccount> findByAccountNumberIgnoreCaseAndDeletedFalse(String accountNumber);

    boolean existsByAccountNumberIgnoreCaseAndDeletedFalse(String accountNumber);
}
