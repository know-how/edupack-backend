package com.edupack.EmployeeEngagement.context.Models;

import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementSection;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Models
 * @DATE : 09/20/2025-20:58
 */
@Entity
@Setter
@Getter
public class HumanResourceEngagementSection extends BaseEntity {
    private String name; // e.g., "Work-Life Balance"

    @OneToMany(mappedBy = "section", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<HumanResourceEngagementQuestion> questions;

    public static HumanResourceEngagementSection fromCommand(CreateHumanResourceEngagementSection createHumanResourceEngagementSection) {
        if (createHumanResourceEngagementSection == null){
            return null;
        }

        HumanResourceEngagementSection humanResourceEngagementSection = new HumanResourceEngagementSection();
        humanResourceEngagementSection.update(createHumanResourceEngagementSection);
        return humanResourceEngagementSection;
    }

    public void update(CreateHumanResourceEngagementSection createHumanResourceEngagementSection) {
        this.setName(createHumanResourceEngagementSection.getName());
    }
}
