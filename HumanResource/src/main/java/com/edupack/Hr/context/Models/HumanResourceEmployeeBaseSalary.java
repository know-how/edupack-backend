package com.edupack.Hr.context.Models;

import com.edupack.Hr.context.services.commands.CreateBaseSalary;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Hr.context.Models
 * @Date 25/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourceEmployeeBaseSalary extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private HumanResourceEmployee employee;

    private Double salary;

    public static HumanResourceEmployeeBaseSalary fromCommand(CreateBaseSalary createBaseSalary){
        if(createBaseSalary == null){
            return null;
        }
        HumanResourceEmployeeBaseSalary humanResourceEmployeeBaseSalary = new HumanResourceEmployeeBaseSalary();
        humanResourceEmployeeBaseSalary.update(createBaseSalary);
        return humanResourceEmployeeBaseSalary;
    }

    public void update(CreateBaseSalary updateBAseSalary){
        this.setSalary(updateBAseSalary.getSalary());
    }
}
