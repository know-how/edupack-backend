package com.edupack.procurement.utilities.Entity;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.procurement.utilities.commands.CreateProcurementCategory;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.Entity
 * @Date 17/11/2022
 */
@Getter
@Setter
@Entity
public class ProcurementCategory extends BaseEntity {
    /* Created by knowhow on 17/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type;


    private String description;

    @Column(nullable = false)
    private Double threshold;

    public static ProcurementCategory fromCommand(CreateProcurementCategory createCategory){
        if (createCategory == null) {
            return null;
        }
        ProcurementCategory procurementCategory = new ProcurementCategory();
        procurementCategory.update(createCategory);
        return procurementCategory;
    }

    public void update(CreateProcurementCategory updateCategory) {
        this.setType(updateCategory.getType());
        this.setDescription(updateCategory.getDescription());
        this.setThreshold(updateCategory.getThreshold());
    }
}
 