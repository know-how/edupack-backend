package com.edupack.commons.jpa;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.persistence.MappedSuperclass;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.commons.jpa
 * @Date 24/10/2023
 */
@EqualsAndHashCode(callSuper = true)
@Data
@MappedSuperclass
public class Weight extends BaseEntity {
    private String name;
    private Double weight;

}
