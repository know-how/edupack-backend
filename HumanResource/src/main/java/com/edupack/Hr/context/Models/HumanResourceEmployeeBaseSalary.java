package com.edupack.Hr.context.Models;

import com.edupack.Hr.context.services.commands.CreateBaseSalary;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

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

    private String name;

    private Double salary;

    public static HumanResourceEmployeeBaseSalary fromCommand(CreateBaseSalary createBaseSalary){
        if(createBaseSalary == null){
            return null;
        }
        HumanResourceEmployeeBaseSalary humanResourceEmployeeBaseSalary = new HumanResourceEmployeeBaseSalary();
        humanResourceEmployeeBaseSalary.update(createBaseSalary);
        return humanResourceEmployeeBaseSalary;
    }

    public void update(CreateBaseSalary updateBaseSalary){
        this.setName(updateBaseSalary.getName());
        this.setSalary(updateBaseSalary.getSalary());
    }
}
