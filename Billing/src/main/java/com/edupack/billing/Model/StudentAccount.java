package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * Maps the V3 {@code student_account} table (Flyway V3__student_billing.sql).
 * The student subledger header — one active account per student
 * ({@code uk_student_account_student UNIQUE (student_id)}).
 * Status per schema CHECK: ACTIVE | FROZEN | CLOSED.
 */
@Entity
@Table(name = "student_account", uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_account_number", columnNames = "account_number"),
        @UniqueConstraint(name = "uk_student_account_student", columnNames = "student_id")
})
@Data
@EqualsAndHashCode(callSuper = true)
public class StudentAccount extends BaseEntity {

    @Column(name = "account_number", nullable = false, length = 50)
    private String accountNumber;

    /** FK -> admission_student.id (cross-module, kept as plain id). */
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    /** FK -> campus.id (cross-module, kept as plain id). */
    @Column(name = "campus_id")
    private Long campusId;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "credit_limit", precision = 19, scale = 4)
    private BigDecimal creditLimit;
}
