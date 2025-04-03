package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupack.projects.Models
 * @Date 12/11/2022
 */
@Getter
@Setter
@Entity
public class AdmissionSelectionCritea extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String formula;

    private String description;
}
 