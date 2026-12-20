package com.edupack.license;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "institute_license")
public class InstituteLicense extends BaseEntity {

    @Column(name = "institute_id", nullable = false)
    private Long instituteId;
    @Column(name = "institute_code", length = 64)
    private String instituteCode;
    @Column(name = "institute_name")
    private String instituteName;
    @Column(name = "country_code", length = 2)
    private String countryCode;
    @Column(name = "license_key", nullable = false)
    private String licenseKey;
    @Column(name = "license_type", nullable = false, length = 32)
    private String licenseType = "STANDARD";
    @Column(name = "issued_to")
    private String issuedTo;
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
    @Column(name = "last_verified_at")
    private LocalDateTime lastVerifiedAt;
    @Column(name = "last_verification_source", length = 50)
    private String lastVerificationSource;
    @Column(name = "last_verification_message", length = 500)
    private String lastVerificationMessage;
    @Column(name = "verification_endpoint", length = 500)
    private String verificationEndpoint;
    @Column(name = "offline_grace_hours")
    private Integer offlineGraceHours = 72;
    @Column(length = 1000)
    private String notes;
}
