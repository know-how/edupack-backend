package com.edupack.Hr.context.Models;

import com.edupack.commons.enums.Gender;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.services.commands.CreateEmployeeDependant;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */

@Getter
@Setter
@Entity
//@Where(clause = "deleted=0")
public class HumanResourceEmployeeDependant extends BaseEntity {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private HumanResourceEmployee employee;

    private String fullname;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String nationalId;

    private String relationship;

    public static HumanResourceEmployeeDependant fromCommand(CreateEmployeeDependant createEmployeeDependant){
        if (createEmployeeDependant == null) {
            return null;
        }

        HumanResourceEmployeeDependant humanResourceEmployeeDependant = new HumanResourceEmployeeDependant();
        humanResourceEmployeeDependant.update(createEmployeeDependant);
        return humanResourceEmployeeDependant;
    }

    public void update(CreateEmployeeDependant updateEmployeeDependant) {
        this.setFullname(updateEmployeeDependant.getFullname());
        this.setGender(updateEmployeeDependant.getGender());
        this.setNationalId(updateEmployeeDependant.getNationalId());
        this.setRelationship(updateEmployeeDependant.getRelationship());
    }
}
 