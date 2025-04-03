package com.edupack.Hr.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.services.commands.CreateDepartment;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.models
 * @Date 14/11/2022
 */
@Getter
@Setter
@Entity
//@Where(clause="deleted=0")
public class HumanResourceDepartment extends BaseEntity
{
    /* Created by knowhow on 14/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String code;

    @ManyToOne
    private HumanResourceEmployee departmentHead;


    private String description;

//    @OneToMany(mappedBy = "department")
//    List<HumanResourceEmployee> employee;

    public static HumanResourceDepartment fromCommand(CreateDepartment createDepartment){
        if (createDepartment == null) {
            return null;
        }
        HumanResourceDepartment humanResourceDepartment = new HumanResourceDepartment();
        humanResourceDepartment.update(createDepartment);
        return humanResourceDepartment;
    }

    public void update(CreateDepartment createDepartment) {
        this.setName(createDepartment.getName());
        this.setCode(createDepartment.getCode());
        this.setDescription(createDepartment.getDescription());
    }
}
 