package com.edupack.Hr.context.Models;

import com.edupack.commons.enums.Gender;
import com.edupack.commons.jpa.Models.BaseEntity;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */
@Entity
//@Where(clause = "deleted=0")
public class HumanResourceEmployeeNextOfKeen extends BaseEntity {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    HumanResourceEmployee employee;

    private String firstname;

    private String lastname;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String nationalId;

    private String phoneNumber;

    private String address;
}
 