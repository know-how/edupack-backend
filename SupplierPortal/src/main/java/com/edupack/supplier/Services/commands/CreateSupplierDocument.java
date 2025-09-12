package com.edupack.supplier.Services.commands;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Services.commands
 * @Date 16/8/2023
 */
@Data
public class CreateSupplierDocument {
    /* Created by knowhow on 16/8/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Attachment should be provided")
    private String docUrl;

    @UpdateTimestamp
    @Column
    // @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @NotBlank(message = "Attachment validity be provided")
    private LocalDate validUntil;

    @NotBlank(message = "Attachment type be provided")
    private Long documentType;

    @NotBlank(message = "Supplier should be provided")
    private Long supplier;
}
 