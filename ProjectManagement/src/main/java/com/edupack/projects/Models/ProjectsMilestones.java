package com.edupack.projects.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.projects.Models
 * @Date 22/7/2023
 */
@Entity
@Getter
@Setter
public class ProjectsMilestones extends BaseEntity {
    /* Created by knowhow on 22/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private ProjectsDetails project;

    @ElementCollection
    private List<String> milestones;
}
 