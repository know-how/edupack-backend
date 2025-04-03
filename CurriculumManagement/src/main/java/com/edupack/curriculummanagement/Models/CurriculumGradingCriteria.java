package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumGradingCriteria;
import lombok.*;

import jakarta.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class CurriculumGradingCriteria extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Integer weight;

    @OneToMany(mappedBy = "gradingCriteria")
    private List<CurriculumRubic> rubrics;

    public static CurriculumGradingCriteria fromCommand(CreateCurriculumGradingCriteria createCurriculumGradingCriteria){
        if (createCurriculumGradingCriteria == null){
            return null;
        }
        CurriculumGradingCriteria curriculumGradingCriteria = new CurriculumGradingCriteria();
        curriculumGradingCriteria.update(createCurriculumGradingCriteria);
        return curriculumGradingCriteria;
    }

    public void update(CreateCurriculumGradingCriteria curriculumGradingCriteria){
        this.setTitle(curriculumGradingCriteria.getTitle());
        this.setDescription(curriculumGradingCriteria.getDescription());
        this.setWeight(curriculumGradingCriteria.getWeight());
    }
}
 