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
@Table(name = "system_license")
public class SystemLicense extends BaseEntity {

    @Column(name = "license_ref", nullable = false, unique = true, length = 64)
    private String licenseRef = "DEFAULT";

    @Column(name = "license_key", length = 255)
    private String licenseKey;

    @Column(name = "license_type", nullable = false, length = 32)
    private String licenseType = "TRIAL";

    @Column(name = "issued_to")
    private String issuedTo;

    @Column(name = "issued_date")
    private LocalDate issuedDate;

    @Column(name = "expires_date")
    private LocalDate expiresDate;

    @Column(name = "grace_days", nullable = false)
    private Integer graceDays = 14;

    @Column(name = "max_users")
    private Integer maxUsers;

    @Column(nullable = false, length = 32)
    private String status = "ACTIVE";

    @Column(length = 1000)
    private String notes;

    @Column(name = "last_checked_date")
    private java.util.Date lastCheckedDate;
}
