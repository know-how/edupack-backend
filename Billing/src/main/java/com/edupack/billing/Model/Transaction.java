package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author yoyo
 * @Project IntelliJ IDEA
 * @Package com.tollgate.models
 * @Date 29/3/2023
 */
@Entity
@Getter
@Setter
public class Transaction extends BaseEntity {
    /* Created by yoyo on 29/3/2023 */



    private Double amount;

    @ManyToOne
    private VehicleDetails vehicle_details;

    @ManyToOne
    private Tollgate tollgate;

}
 