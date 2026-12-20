package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.campus.Models.Campus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "asset_location")
@Getter
@Setter
public class AssetLocation extends BaseEntity {

    @Column(name = "code", length = 32)
    private String code;

    @Column(name = "location_name", nullable = false, length = 120)
    private String locationName;

    @Column(name = "area", length = 120)
    private String area;

    @Column(name = "notes", length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "campus_id")
    private Campus campus;
}
