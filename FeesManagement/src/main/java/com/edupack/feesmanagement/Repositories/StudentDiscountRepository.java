package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.StudentDiscount;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentDiscountRepository extends BaseDao<StudentDiscount> {
    List<StudentDiscount> findByDeletedFalseOrderByCreatedDateDesc();
    List<StudentDiscount> findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(Long studentId);
    boolean existsByStudent_IdAndDiscount_IdAndAcademicYear_IdAndDeletedFalse(Long studentId, Long discountId, Long academicYearId);
    long countByDiscount_IdAndDeletedFalse(Long discountId);
}
