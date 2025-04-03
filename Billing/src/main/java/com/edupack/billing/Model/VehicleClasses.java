package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author yoyo
 * @Project IntelliJ IDEA
 * @Package com.tollgate.models
 * @Date 29/3/2023
 */
@Entity
@Getter
@Setter
public class VehicleClasses extends BaseEntity {
    /* Created by yoyo on 29/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String class_name;
    private String description;
    private Double amount;
}
 