package com.edupack.projects.Models;

import jakarta.persistence.OneToOne;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.projects.Models
 * @Date 22/7/2023
 */
public class ProjectsStackholders {
    /* Created by knowhow on 22/7/2023 */



    @OneToOne
    private ProjectsDetails project;

    private List<String> stackholder;
}
 