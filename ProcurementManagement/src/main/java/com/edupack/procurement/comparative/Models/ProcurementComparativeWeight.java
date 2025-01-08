package com.edupack.procurement.comparative.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.commons.jpa.Weight;
import com.edupack.procurement.comparative.service.commads.CreateComparativeWeight;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.procurement.comparative.Models
 * @Date 24/10/2023
 */
@Entity
@Getter
@Setter
public class ProcurementComparativeWeight extends Weight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public static ProcurementComparativeWeight fromCommand(CreateComparativeWeight createComparativeWeight){
        if (createComparativeWeight == null){
            return null;
        }
        ProcurementComparativeWeight procurementComparativeWeight = new ProcurementComparativeWeight();
        procurementComparativeWeight.update(createComparativeWeight);
        return procurementComparativeWeight;
    }

    public void update(CreateComparativeWeight updateComparativeWeight){
        this.setName(updateComparativeWeight.getName());
        this.setWeight(updateComparativeWeight.getWeight());
    }
}
