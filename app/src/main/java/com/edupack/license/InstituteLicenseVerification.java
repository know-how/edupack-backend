package com.edupack.license;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "institute_license_verification")
public class InstituteLicenseVerification extends BaseEntity {

    @Column(name = "license_id", nullable = false)
    private Long licenseId;
    @Column(name = "institute_id")
    private Long instituteId;
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt = LocalDateTime.now();
    @Column(name = "verification_source", length = 50)
    private String verificationSource;
    @Column(name = "previous_status", length = 32)
    private String previousStatus;
    @Column(name = "new_status", length = 32)
    private String newStatus;
    @Column(length = 500)
    private String message;
    @Column(name = "remote_reference")
    private String remoteReference;
}
