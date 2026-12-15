package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumRubic;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class CurriculumRubic extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */



    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private int level;

    @ManyToOne
    @JoinColumn(name = "grading_criteria_id")
    private CurriculumGradingCriteria gradingCriteria;

    public static CurriculumRubic fromCommand(CreateCurriculumRubic createCurriculumRubic){
        if (createCurriculumRubic == null){
            return null;
        }
        CurriculumRubic curriculumRubic = new CurriculumRubic();
        curriculumRubic.update(createCurriculumRubic);
        return curriculumRubic;
    }

    public void update(CreateCurriculumRubic createCurriculumRubic){
        this.setTitle(createCurriculumRubic.getTitle());
        this.setDescription(createCurriculumRubic.getDescription());
        this.setLevel(createCurriculumRubic.getLevel());
    }
}
 