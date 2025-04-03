package com.edupack.Payroll.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayGrade;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Repositories
 * @DATE : 01/22/2025
 */
@Repository
public interface HumanResourcePayrollPayGradeRepository extends BaseDao<HumanResourcePayrollPayGrade> {
    boolean existsByPayGradeName(HumanResourceEmployeeGrade payGradeName);
    boolean existsByPayGradeNameAndIdIsNot(HumanResourceEmployeeGrade payGradeName, Long id);
}
