package com.edupack.license;

import com.edupack.commons.jpa.BaseDao;

import java.util.List;

public interface InstituteLicenseVerificationRepository extends BaseDao<InstituteLicenseVerification> {
    List<InstituteLicenseVerification> findByLicenseIdOrderByVerifiedAtDescIdDesc(Long licenseId);
}
