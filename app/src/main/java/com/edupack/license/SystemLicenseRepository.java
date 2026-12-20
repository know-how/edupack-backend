package com.edupack.license;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SystemLicenseRepository extends JpaRepository<SystemLicense, Long> {
    Optional<SystemLicense> findByLicenseRefAndDeletedFalse(String licenseRef);
}
