package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "asset_classification")
@Getter
@Setter
public class AssetClassification extends BaseEntity {

    @Column(name = "code", length = 32)
    private String code;

    @Column(name = "classification", nullable = false, length = 120)
    private String classification;

    @Column(name = "notes", length = 500)
    private String notes;
}
