package com.edupack.commons.Entity;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToOne;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.commons
 * @Date 5/3/2023
 */
@EqualsAndHashCode(callSuper = true)
@Data
@MappedSuperclass
public class Approver extends BaseEntity {
    /* Created by knowhow on 5/3/2023 */

    @OneToOne()
    private HumanResourceEmployee approver;
}
 