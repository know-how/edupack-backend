package com.edupack.license;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "license_issuance")
public class LicenseIssuance extends BaseEntity {

    @Column(name = "license_key", nullable = false, unique = true)
    private String licenseKey;
    @Column(name = "license_type", nullable = false, length = 32)
    private String licenseType = "STANDARD";
    @Column(name = "issued_to")
    private String issuedTo;
    @Column(name = "institute_code", length = 64)
    private String instituteCode;
    @Column(name = "country_code", length = 2)
    private String countryCode;
    @Column(name = "issued_date")
    private LocalDate issuedDate;
    @Column(name = "expires_date")
    private LocalDate expiresDate;
    @Column(name = "grace_days")
    private Integer graceDays = 14;
    @Column(name = "max_users")
    private Integer maxUsers;
    @Column(name = "max_campuses")
    private Integer maxCampuses;
    @Column(length = 32)
    private String status = "ACTIVE";
    private String signature;
    @Column(length = 1000)
    private String notes;
}
