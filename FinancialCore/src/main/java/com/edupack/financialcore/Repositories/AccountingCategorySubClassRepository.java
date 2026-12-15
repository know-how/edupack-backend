package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.AccountingCategorySubClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountingCategorySubClassRepository extends JpaRepository<AccountingCategorySubClass, Long> {

    List<AccountingCategorySubClass> findByDeletedFalseOrderByCategoryClassIdAscNameAsc();

    List<AccountingCategorySubClass> findByCategoryClassIdAndDeletedFalseOrderByNameAsc(Long categoryClassId);

    Optional<AccountingCategorySubClass> findByIdAndDeletedFalse(Long id);
}
