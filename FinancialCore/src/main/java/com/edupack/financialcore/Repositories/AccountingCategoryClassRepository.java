package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.AccountingCategoryClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountingCategoryClassRepository extends JpaRepository<AccountingCategoryClass, Long> {

    List<AccountingCategoryClass> findByDeletedFalseOrderByReportingOrderAscNameAsc();

    Optional<AccountingCategoryClass> findByNameIgnoreCaseAndDeletedFalse(String name);

    Optional<AccountingCategoryClass> findByIdAndDeletedFalse(Long id);
}
