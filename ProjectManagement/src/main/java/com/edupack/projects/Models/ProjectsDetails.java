package com.edupack.projects.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import com.edupack.projects.services.commands.CreateProject;

import jakarta.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.projects.Models
 * @Date 22/7/2023
 */

@Entity
@Getter
@Setter
public class ProjectsDetails extends BaseEntity {
    /* Created by knowhow on 22/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String code;

    private String description;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date start_date;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date end_date;

    @OneToOne
    private HumanResourceEmployee project_manager;

    private String deliverables;

    public static ProjectsDetails fromCommand(CreateProject createProject){
        if (createProject == null) {
            return null;
        }
        ProjectsDetails projectsDetails = new ProjectsDetails();
        projectsDetails.update(createProject);
        return projectsDetails;
    }

    public void update(CreateProject updateProject){
        this.setName(updateProject.getName());
        this.setCode(updateProject.getCode());
        this.setDescription(updateProject.getDescription());
    }

}
 