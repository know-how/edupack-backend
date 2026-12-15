package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "procurement_fund_type")
@Getter
@Setter
public class ProcurementFundType extends BaseEntity {

    @Column(name = "description", nullable = false, length = 120)
    private String description;
}
