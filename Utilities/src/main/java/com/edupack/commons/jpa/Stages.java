package com.edupack.commons.jpa;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models.Commons
 * @Date 9/11/2022
 */
@EqualsAndHashCode(callSuper = true)
@Data
@MappedSuperclass
public class Stages extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    private String name;
    private Boolean enabled;

    @Column(nullable = false)
    private Integer priority;

}
 