package com.edupack.hr.context.models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.services.Create.CreateDepartment;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.List;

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

    public void update(CreateDepartment updateSchool) {
        this.setName(updateSchool.getName());
        this.setCode(updateSchool.getCode());
        this.setDescription(updateSchool.getDescription());
    }
}
 