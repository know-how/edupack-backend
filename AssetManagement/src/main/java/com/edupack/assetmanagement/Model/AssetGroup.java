package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "asset_group")
@Getter
@Setter
public class AssetGroup extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "type_id", nullable = false)
    private AssetType type;

    @Column(name = "code", length = 32)
    private String code;

    @Column(name = "group_name", nullable = false, length = 120)
    private String groupName;

    @Column(name = "notes", length = 500)
    private String notes;
}
