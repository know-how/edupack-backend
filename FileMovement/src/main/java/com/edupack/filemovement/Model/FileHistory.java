package com.edupack.filemovement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Audit trail entry for a file movement (borrow, return, transfer, decline).
 */
@Entity
@Table(name = "file_history")
@Getter
@Setter
public class FileHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "file_detail_id", nullable = false)
    private FileDetail fileDetail;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "request_id")
    private FileRequest fileRequest;

    @Column(name = "borrowed_by")
    private Long borrowedBy;

    @Column(name = "date_borrowed")
    private LocalDate dateBorrowed;

    @Column(name = "issued_by")
    private String issuedBy;

    @Column(name = "type", nullable = false)
    private String type;
}
