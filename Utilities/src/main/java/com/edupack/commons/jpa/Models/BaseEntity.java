package com.edupack.commons.jpa.Models;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

@MappedSuperclass
@Data
// Add indexes to the base entity for common queries
//@Table(indexes = {
//        @Index(name = "idx_id", columnList = "id"),
//        @Index(name = "idx_deleted", columnList = "deleted"),
//        @Index(name = "idx_active", columnList = "active"),
//        @Index(name = "idx_created_date", columnList = "createdDate")
//})
public class BaseEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedBy
    @Column
    private String createdBy;

    @LastModifiedBy
    @Column
    private String lastModifiedBy;

    @UpdateTimestamp
    @Column
    // @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastModifiedDate;

    @CreationTimestamp
    @Column
    // @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdDate;

    @Version
    private Integer version;

    @Column(columnDefinition = "TINYINT default 0")
    private boolean deleted;

    @Column(columnDefinition = "TINYINT default 1")
    private boolean active;


    public BaseEntity() {
        this.active = true;
    }
}
