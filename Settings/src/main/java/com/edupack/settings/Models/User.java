package com.edupack.admission.Models;

import com.edupack.Model.AbstractEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 6/11/2022
 */
@Entity
public class User extends AbstractEntity {
    /* Created by knowhow on 6/11/2022 */
    @Column(unique = true)
    private String username;

    @Column(unique = true)
    private String email;

//    @Column(unique = true)
    private String password;

    private Boolean is_active;
    private Boolean access_level;

    @OneToOne
    @JoinColumn(name = "employee_id")
    private HumanResourceEmployee employee;
}
 