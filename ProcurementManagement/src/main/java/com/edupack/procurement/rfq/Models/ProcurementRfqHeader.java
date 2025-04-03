package com.edupack.procurement.rfq.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.parameters.currency.context.Currency;
import com.edupack.procurement.rfq.Models.Enums.RfqStatus;
import com.edupack.procurement.rfq.services.commands.CreateRfqHeader;
import com.edupack.procurement.utilities.Entity.ProcurementCategory;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.Models
 * @Date 29/7/2023
 */
@Entity
@Setter
@Getter
public class ProcurementRfqHeader extends BaseEntity {
    /* Created by knowhow on 29/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String rfq_number;

    @OneToOne
    private Currency currency;

    @OneToOne
    private HumanResourceEmployee created_by;

    @Enumerated(EnumType.STRING)
    private RfqStatus status;

    @OneToOne
    private ProcurementCategory category;

    private String description;

    @CreationTimestamp
    @Column
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDate openingDate;

    @CreationTimestamp
    @Column
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDate closingDate;

    public static ProcurementRfqHeader fromCommand(CreateRfqHeader createRfqHeader){
        if(createRfqHeader == null){
            return null;
        }
        ProcurementRfqHeader rfqHeader = new ProcurementRfqHeader();
        rfqHeader.update(createRfqHeader);
        return rfqHeader;
    }

    public void update(CreateRfqHeader updateRfqHeader){
        this.setOpening_date(updateRfqHeader.getOpening_date());
        this.setClosing_date(updateRfqHeader.getClosing_date());
        this.setStatus(updateRfqHeader.getStatus());
        this.setDescription(updateRfqHeader.getDescription());
        this.setRfq_number(updateRfqHeader.getRfq_number());
    }
}
 