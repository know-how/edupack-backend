package com.edupack.procurement.requisition.Models;

import com.edupack.procurement.utilities.Entity.ProcurementCategory;
import com.edupack.procurement.utilities.Enum.RequestStatus;
import com.edupack.procurement.utilities.Enum.RequestType;
import com.edupack.procurement.utilities.Entity.ProcurementUnit;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.parameters.currency.context.Currency;
import com.edupack.procurement.requisition.service.commads.CreateRequisition;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */

@Getter
@Setter
@Entity
public class ProcurementRequisition extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    private RequestType type;

    @OneToOne
    private Currency currency;

    @OneToOne
    private ProcurementUnit unit;

    @ManyToOne
    private ProcurementRequisitionStage stage;

    @OneToOne
    private ProcurementCategory category;

    @Column(nullable = false)
    private String reason;

    private Double quantity;
    private Double unit_cost;

    @OneToOne
    private HumanResourceDepartment department;

    private Double total_cost;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    private String attachment_file;

    public static ProcurementRequisition fromCommand(CreateRequisition createRequisition){
        if(createRequisition == null){
            return null;
        }
        ProcurementRequisition procurementRequisition = new ProcurementRequisition();
        procurementRequisition.update(createRequisition);
        return procurementRequisition;
    }

    public void update(CreateRequisition updateRequisition) {
        this.setName(updateRequisition.getName());
        this.setDescription(updateRequisition.getDescription());
        this.setType(updateRequisition.getType());
        this.setReason(updateRequisition.getReason());
        this.setUnit_cost(updateRequisition.getUnit_cost());
        this.setQuantity(updateRequisition.getQuantity());
        this.setAttachment_file(updateRequisition.getAttachment_file());
        this.setTotal_cost(
                (BigDecimal.valueOf(updateRequisition.getUnit_cost()).multiply(BigDecimal.valueOf(updateRequisition.getQuantity()))).doubleValue()
        );
    }
}
 