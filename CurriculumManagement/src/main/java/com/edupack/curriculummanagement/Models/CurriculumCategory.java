package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCategoryCommand;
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

    public static CurriculumCategory fromCommand(CreateCategoryCommand createCategoryCommand){
        if (createCategoryCommand == null) {
            return null;
        }

        CurriculumCategory curriculumCategory = new CurriculumCategory();
        curriculumCategory.update(createCategoryCommand);

        return curriculumCategory;
    }

    public void update(CreateCategoryCommand updateCategoryCommand) {
        this.setCategory(updateCategoryCommand.getCategory());
        this.setDescription(updateCategoryCommand.getDescription());
    }

}
 