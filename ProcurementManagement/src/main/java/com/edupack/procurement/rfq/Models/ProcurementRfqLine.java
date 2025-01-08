package com.edupack.procurement.rfq.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.procurement.requisition.Models.ProcurementRequisition;
import com.edupack.procurement.rfq.services.commands.CreateRfqLine;
import com.edupack.supplier.Models.Supplier;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.Models
 * @Date 29/7/2023
 */
@Entity
@Setter
@Getter
public class ProcurementRfqLine extends BaseEntity {
    /* Created by knowhow on 29/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ProcurementRfqHeader header;

    @OneToOne
    private ProcurementRequisition requisition;

    @OneToOne
    private Supplier initial_supplier;

    @OneToOne
    private Supplier final_supplier;

    private String comments;
    private String supervisor_comments;

    public static ProcurementRfqLine fromCommand(CreateRfqLine createRfqLine){
        if(createRfqLine == null){
            return null;
        }
        ProcurementRfqLine rfqLine = new ProcurementRfqLine();
        rfqLine.update(createRfqLine);
        return rfqLine;
    }

    public void update(CreateRfqLine updateRfqLine){
        this.setComments(updateRfqLine.getComments());
        this.setSupervisor_comments(updateRfqLine.getSupervisor_comments());
    }
}
 