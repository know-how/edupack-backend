package com.edupack.hr.context.models;

import com.edupack.commons.jpa.BaseEntity;
import lombok.Data;
import org.hibernate.annotations.Where;

import javax.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Models
 * @Date 8/11/2022
 */
@Entity
@Where(clause = "deleted=0")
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
 