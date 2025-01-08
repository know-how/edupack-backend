package com.edupack.procurement.utilities.Entity;

import com.edupack.procurement.utilities.commands.CreateUnit;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
public class ProcurementUnit extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    public static ProcurementUnit fromCommand(CreateUnit createUnit){
        if(createUnit == null){
            return null;
        }

        ProcurementUnit procurementUnit = new ProcurementUnit();
        procurementUnit.update(createUnit);
        return procurementUnit;

    }

    public void update(CreateUnit updateUnit) {
        this.setName(updateUnit.getName());
        this.setDescription(updateUnit.getDescription());
    }
}
 