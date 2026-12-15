package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "procurement_item_unit")
@Getter
@Setter
public class ProcurementItemUnit extends BaseEntity {

    @Column(name = "unit", nullable = false, length = 80)
    private String unit;

    @Column(name = "code", length = 40)
    private String code;
}
