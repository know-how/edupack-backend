package com.edupack.license;

import com.edupack.commons.jpa.BaseDao;

import java.util.Optional;

public interface LicenseIssuanceRepository extends BaseDao<LicenseIssuance> {
    Optional<LicenseIssuance> findByLicenseKeyIgnoreCaseAndDeletedFalse(String licenseKey);
}
