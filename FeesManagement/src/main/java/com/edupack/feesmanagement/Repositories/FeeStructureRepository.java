package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.FeeStructure;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Repositories
 * @DATE : 06/24/2025
 */
@Repository
public interface FeeStructureRepository extends BaseDao<FeeStructure> {
    boolean existsByNameAndAdmissionAcademicYear_Id(String name,  Long academicYearId);
    boolean existsByNameAndAdmissionAcademicYear_IdAndIdIsNot(String name, Long id);
}
