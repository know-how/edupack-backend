package com.edupack.hr.context.models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.services.Create.CreateSection;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Where;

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
public class HumanResourceSection extends BaseEntity {
    /* Created by knowhow on 5/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceSubDepartment subDepartment;

    public static HumanResourceSection fromCommand(CreateSection createSection){
        if (createSection == null) {
            return null;
        }
        HumanResourceSection humanResourceSection = new HumanResourceSection();
        humanResourceSection.update(createSection);
        return humanResourceSection;
    }

    public void update(CreateSection updateSection) {
        this.setName(updateSection.getName());
        this.setCode(updateSection.getCode());
        this.setDescription(updateSection.getDescription());
    }
}
 