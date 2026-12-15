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

/**
 * Captured content/pages belonging to a registered physical file.
 */
@Entity
@Table(name = "file_content")
@Getter
@Setter
public class FileContent extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "file_detail_id", nullable = false)
    private FileDetail fileDetail;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "pages", nullable = false)
    private Double pages = 0.0;
}
