package com.edupack.procurement.utilities.Entity;

import com.edupack.procurement.utilities.commands.CreateProcuremnetConfiguration;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
public class ProcurementConfiguration extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer holding_period;

    public static ProcurementConfiguration fromCommand(CreateProcuremnetConfiguration createProcuremnetConfiguration) {
        if (createProcuremnetConfiguration == null) {
            return null;
        }

        ProcurementConfiguration procurementConfiguration = new ProcurementConfiguration();
        procurementConfiguration.update(createProcuremnetConfiguration);
        return procurementConfiguration;
    }

    public void update(CreateProcuremnetConfiguration updateProcuremnetConfiguration) {
        this.setHolding_period(updateProcuremnetConfiguration.getHolding_period());
    }
}
 