package com.edupack.Hr.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.services.commands.CreateGrade;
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
public class HumanResourceEmployeeGrade extends BaseEntity {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String grade;

//    @OneToMany(mappedBy = "grade")
//    List<HumanResourceDesignation> designation;

    public static HumanResourceEmployeeGrade fromCommand(CreateGrade createGrade){
        if (createGrade == null) {
            return null;
        }
        HumanResourceEmployeeGrade humanResourceEmployeeGrade = new HumanResourceEmployeeGrade();
        humanResourceEmployeeGrade.update(createGrade);
        return humanResourceEmployeeGrade;
    }

    public void update(CreateGrade updateGrade) {
        this.setGrade(updateGrade.getGrade());
    }
}
 