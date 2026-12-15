package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.AccountingCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountingCategoryRepository extends JpaRepository<AccountingCategory, Long> {

    List<AccountingCategory> findByDeletedFalseOrderByCategorySubClassIdAscNameAsc();

    List<AccountingCategory> findByCategorySubClassIdAndDeletedFalseOrderByNameAsc(Long subClassId);

    Optional<AccountingCategory> findByIdAndDeletedFalse(Long id);
}
