package com.edupack.Hr.context.models;

import com.edupack.Hr.context.services.commands.SubDepartmentCommand;
import com.edupack.commons.jpa.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 5/11/2022
 */
@Getter
@Setter
@Entity
//@Where(clause = "deleted=0")
//@Table(uniqueConstraints={@UniqueConstraint(columnNames = {"id_1" , "id_2"})})
public class HumanResourceSubDepartment extends BaseEntity {
    /* Created by knowhow on 5/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true,nullable = false)
    private String name;

    @Column(unique = true,nullable = false)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceDepartment department;

//    @OneToMany(mappedBy = "subDepartment")
//    List<HumanResourceEmployee> employee;

    private String description;


    public static HumanResourceSubDepartment fromCommand(SubDepartmentCommand createDto) {
        if (createDto == null) {
            return null;
        }

        HumanResourceSubDepartment humanResourceSubDepartment = new HumanResourceSubDepartment();
        humanResourceSubDepartment.update(createDto);

        return humanResourceSubDepartment;

    }

    public void update(SubDepartmentCommand createSubDepartmentCommand) {

        this.setName(createSubDepartmentCommand.getName());
        this.setCode(createSubDepartmentCommand.getCode());
        this.setDescription(createSubDepartmentCommand.getDescription());

    }
}
 