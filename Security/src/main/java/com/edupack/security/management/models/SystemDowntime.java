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
@Table(name = "system_downtime")
public class SystemDowntime extends BaseEntity {
    @Column(nullable = false)
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private long durationSeconds;
    @Column(length = 1000)
    private String reason;
    @Column(length = 80)
    private String detectedBy = "SCHEDULER";
    private boolean resolved;
}
