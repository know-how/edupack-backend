package com.edupack.license;

import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface InstituteLicenseRepository extends BaseDao<InstituteLicense> {
    List<InstituteLicense> findByDeletedFalseOrderByIdDesc();
    Optional<InstituteLicense> findByLicenseKeyIgnoreCaseAndDeletedFalse(String licenseKey);
    Optional<InstituteLicense> findFirstByInstituteIdAndDeletedFalseOrderByIdDesc(Long instituteId);
    Optional<InstituteLicense> findByIdAndDeletedFalse(Long id);
}
