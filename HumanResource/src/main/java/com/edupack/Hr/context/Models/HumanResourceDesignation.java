package com.edupack.Hr.context.Models;

import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayGrade;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.services.commands.CreateDesignation;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
//@Where(clause = "deleted=0")
public class HumanResourceDesignation extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String title;

    @Column(nullable=false)
    private String description;

    @ManyToOne()
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceEmployeeGrade grade;

    @ManyToOne()
    private HumanResourcePayrollPayGrade payGrade;

//    @OneToMany(mappedBy = "position")
//    List<HumanResourceEmployee> employee;

    public static HumanResourceDesignation fromCommand(CreateDesignation createDesignation){
        if (createDesignation == null) {
            return null;
        }
        HumanResourceDesignation humanResourceDesignation = new HumanResourceDesignation();
        humanResourceDesignation.update(createDesignation);
        return(humanResourceDesignation);
    }

    public void update(CreateDesignation updateDesignation) {
        this.setTitle(updateDesignation.getTitle());
        this.setDescription(updateDesignation.getDescription());
    }
}
 