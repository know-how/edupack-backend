package com.edupack.Recruitment.context.Models;

import com.edupack.Recruitment.context.services.commands.CreateJobCategory;
import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.models
 * @Date 15/11/2022
 */
@Getter
@Setter
@Entity
public class RecruitmentJobCategory extends BaseEntity {
    /* Created by knowhow on 15/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String category;
    private String description;

    public static RecruitmentJobCategory fromCommand(CreateJobCategory createJobCategory) {
        if(createJobCategory == null){
            return null;
        }

        RecruitmentJobCategory recruitmentJobCategory= new RecruitmentJobCategory();
        recruitmentJobCategory.update(createJobCategory);
        return recruitmentJobCategory;
    }

    public void update(CreateJobCategory updateJobCategory) {
        this.setCategory(updateJobCategory.getCategory());
        this.setDescription(updateJobCategory.getDescription());
    }
}
 