package com.edupack.security.management.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.user.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "security_audit_log")
public class SecurityAuditLog extends BaseEntity {

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(length = 128)
    private String username;

    @Column(nullable = false, length = 80)
    private String eventType;

    @Column(nullable = false, length = 24)
    private String severity = "INFO";

    @Column(length = 64)
    private String ipAddress;

    @Column(length = 512)
    private String userAgent;

    @Column(columnDefinition = "text")
    private String details;

    @Column(length = 120)
    private String module;

    @Column(length = 255)
    private String action;

    @Column(name = "http_method", length = 12)
    private String httpMethod;

    @Column(name = "request_path", length = 512)
    private String requestPath;

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(length = 30)
    private String outcome;

    @Column(name = "resource_id", length = 120)
    private String resourceId;

    @Column(nullable = false)
    private LocalDateTime occurredAt = LocalDateTime.now();
}
