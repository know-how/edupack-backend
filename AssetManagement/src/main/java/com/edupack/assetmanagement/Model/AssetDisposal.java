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

import java.time.LocalDate;

@Entity
@Table(name = "asset_disposal")
@Getter
@Setter
public class AssetDisposal extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "date_disposed")
    private LocalDate dateDisposed;

    @Column(name = "disposal_type", length = 64)
    private String disposalType;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "disposer", length = 120)
    private String disposer;

    @Column(name = "permission_path", length = 1000)
    private String permissionPath;
}
