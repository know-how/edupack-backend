package com.edupack.EmployeeEngagement.context.Models;

import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementAnswerCategory;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Models
 * @DATE : 09/20/2025-20:50
 */
@Entity
@Setter
@Getter
public class HumanResourceEngagementAnswerCategory extends BaseEntity {
    private String category; // e.g., "Satisfaction Scale"

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference // Prevents infinite recursion in JSON serialization
    @JsonIgnore
    private List<HumanResourceEngagementAnswerCategoryOption> options;

    public static HumanResourceEngagementAnswerCategory fromCommand(CreateHumanResourceEngagementAnswerCategory createHumanResourceEngagementAnswerCategory) {
        if (createHumanResourceEngagementAnswerCategory == null) {
            return null;
        }

        HumanResourceEngagementAnswerCategory answerCategory = new HumanResourceEngagementAnswerCategory();
        answerCategory.update(createHumanResourceEngagementAnswerCategory);
        return answerCategory;
    }

    public void update(CreateHumanResourceEngagementAnswerCategory createHumanResourceEngagementAnswerCategory) {
        this.setCategory(createHumanResourceEngagementAnswerCategory.getCategory());
    }
}
