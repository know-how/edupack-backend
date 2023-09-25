package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.models
 * @Date 25/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourcePayrollDeductions extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Double percentage;

    @OneToMany(fetch=FetchType.LAZY,cascade = CascadeType.ALL)
    private List<HumanResourceEmployee> employee;


}
