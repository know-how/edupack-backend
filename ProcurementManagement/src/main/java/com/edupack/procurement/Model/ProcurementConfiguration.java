package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "procurement_configuration")
@Getter
@Setter
public class ProcurementConfiguration extends BaseEntity {

    @Column(name = "goods_threshold", precision = 19, scale = 4)
    private BigDecimal goodsThreshold;

    @Column(name = "construction_threshold", precision = 19, scale = 4)
    private BigDecimal constructionThreshold;

    @Column(name = "services_threshold", precision = 19, scale = 4)
    private BigDecimal servicesThreshold;

    @Column(name = "hold_threshold")
    private Integer holdThreshold;
}
