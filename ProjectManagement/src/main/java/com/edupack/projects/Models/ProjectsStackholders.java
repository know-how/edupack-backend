package com.edupack.projects.Models;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.projects.Models
 * @Date 22/7/2023
 */
public class ProjectsStackholders {
    /* Created by knowhow on 22/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private ProjectsDetails project;

    private List<String> stackholder;
}
 