package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.Models.Enums.FeeStructureStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeeStructureRepository extends BaseDao<FeeStructure> {
    boolean existsByNameAndAdmissionAcademicYear_Id(String name, Long academicYearId);
    List<FeeStructure> findByDeletedFalseOrderByCreatedDateDesc();
    List<FeeStructure> findByDeletedFalseAndStatusOrderByCreatedDateDesc(FeeStructureStatus status);

    @Query("select max(f.structureVersion) from FeeStructure f where f.deleted = false and f.program.id = :programId " +
            "and f.admissionAcademicYear.id = :academicYearId and f.yearOfStudy = :yearOfStudy " +
            "and f.studentCategory = :studentCategory and f.currency.id = :currencyId")
    Integer findMaxVersion(@Param("programId") Long programId,
                           @Param("academicYearId") Long academicYearId,
                           @Param("yearOfStudy") Integer yearOfStudy,
                           @Param("studentCategory") com.edupack.feesmanagement.Models.Enums.StudentCategory studentCategory,
                           @Param("currencyId") Long currencyId);

    @Query("select f from FeeStructure f where f.deleted = false and f.program.id = :programId " +
            "and f.admissionAcademicYear.id = :academicYearId and f.yearOfStudy = :yearOfStudy " +
            "and f.studentCategory = :studentCategory and f.currency.id = :currencyId " +
            "and f.structureVersion = :version")
    Optional<FeeStructure> findIdentity(@Param("programId") Long programId,
                                        @Param("academicYearId") Long academicYearId,
                                        @Param("yearOfStudy") Integer yearOfStudy,
                                        @Param("studentCategory") com.edupack.feesmanagement.Models.Enums.StudentCategory studentCategory,
                                        @Param("currencyId") Long currencyId,
                                        @Param("version") Integer version);
}
