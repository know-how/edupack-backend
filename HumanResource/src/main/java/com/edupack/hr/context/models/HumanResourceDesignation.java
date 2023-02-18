package com.edupack.hr.context.models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.services.Create.CreateDesignation;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
@Where(clause = "deleted=0")
public class HumanResourceDesignation extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable=false)
    private String title;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    private HumanResourceEmployeeGrade grade;

    @OneToMany(mappedBy = "position")
    List<HumanResourceEmployee> employee;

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
 