package com.edupack.supplier.Models;

import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Models
 * @Date 16/8/2023
 */
@Entity
@Getter
@Setter
public class SupplierQuotation extends BaseEntity {
    /* Created by knowhow on 16/8/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

}
 