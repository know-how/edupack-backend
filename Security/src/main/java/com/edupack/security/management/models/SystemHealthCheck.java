package com.edupack.security.management.models;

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
@Table(name = "system_health_check")
public class SystemHealthCheck extends BaseEntity {
    @Column(nullable = false, length = 20)
    private String status = "UP";
    @Column(nullable = false)
    private LocalDateTime checkedAt = LocalDateTime.now();
    private Long responseTimeMs = 0L;
    @Column(length = 1000)
    private String details;
    @Column(length = 80)
    private String source = "SCHEDULER";
}
