package com.edupack.admission.Models;

import com.edupack.Model.AbstractEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import static jakarta.persistence.GenerationType.AUTO;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 5/11/2022
 */

@Entity
public class UserRoles extends AbstractEntity {
    /* Created by knowhow on 5/11/2022 */
    @Id
    @GeneratedValue
    private Long id;
    private String name;
}
 