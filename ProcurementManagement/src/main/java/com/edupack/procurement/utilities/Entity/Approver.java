package com.edupack.procurement.utilities.Entity;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.models.HumanResourceEmployee;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.MappedSuperclass;
import javax.persistence.OneToMany;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models.Commons
 * @Date 9/11/2022
 */
@EqualsAndHashCode(callSuper = true)
@Data
@MappedSuperclass
public class Approver extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @OneToMany
    private List<HumanResourceEmployee> approver;

}
 