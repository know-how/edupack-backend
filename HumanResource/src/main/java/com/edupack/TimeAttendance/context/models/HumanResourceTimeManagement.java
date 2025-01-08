package com.edupack.TimeAttendance.context.models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */
@Entity
@Getter
@Setter
public class HumanResourceTimeManagement extends BaseEntity {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;

    @ManyToOne
    private HumanResourceEmployee employee;
}
 