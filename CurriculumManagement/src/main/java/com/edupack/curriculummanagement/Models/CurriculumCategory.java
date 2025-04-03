package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCategory;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class CurriculumCategory extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String category;
    private String description;

    public static CurriculumCategory fromCommand(CreateCurriculumCategory createCurriculumCategory){
        if (createCurriculumCategory == null) {
            return null;
        }

        CurriculumCategory curriculumCategory = new CurriculumCategory();
        curriculumCategory.update(createCurriculumCategory);

        return curriculumCategory;
    }

    public void update(CreateCurriculumCategory updateCategoryCommand) {
        this.setCategory(updateCategoryCommand.getCategory());
        this.setDescription(updateCategoryCommand.getDescription());
    }

}
 