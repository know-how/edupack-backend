package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.LedgerAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, Long> {

    Optional<LedgerAccount> findByAccountNumberAndFiscalYearId(String accountNumber, Long fiscalYearId);

    Optional<LedgerAccount> findByIdAndDeletedFalse(Long id);

    List<LedgerAccount> findByFiscalYearIdAndDeletedFalseOrderByAccountNumberAsc(Long fiscalYearId);

    List<LedgerAccount> findByAccountNumberAndDeletedFalse(String accountNumber);

    List<LedgerAccount> findByDeletedFalseOrderByAccountNumberAsc();

    boolean existsByAccountNumberAndFiscalYearId(String accountNumber, Long fiscalYearId);

    @Query("select coalesce(sum(l.currentBalance), 0) from LedgerAccount l")
    java.math.BigDecimal sumCurrentBalances();

    @Query("select l.accountType, count(l) from LedgerAccount l group by l.accountType")
    List<Object[]> countGroupedByAccountType();

    @Query("select l.accountType, coalesce(sum(l.currentBalance), 0) from LedgerAccount l group by l.accountType")
    List<Object[]> sumBalancesGroupedByAccountType();
}
