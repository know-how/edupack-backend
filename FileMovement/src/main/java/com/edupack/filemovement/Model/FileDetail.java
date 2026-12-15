package com.edupack.filemovement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * A registered physical file in the registry.
 */
@Entity
@Table(name = "file_detail")
@Getter
@Setter
public class FileDetail extends BaseEntity {

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "serial_no", nullable = false, unique = true)
    private String serialNo;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "status", nullable = false)
    private String status = "AVAILABLE";

    @Column(name = "issued_to")
    private Long issuedTo;
}
