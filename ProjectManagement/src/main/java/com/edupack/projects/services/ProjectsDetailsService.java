package com.edupack.projects.services;

import com.edupack.commons.service.DomainService;
import com.edupack.projects.Models.ProjectsDetails;
import com.edupack.projects.services.commands.CreateProject;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.projects.services
 * @Date 22/7/2023
 */
public interface ProjectsDetailsService extends DomainService<ProjectsDetails, CreateProject,CreateProject> {
}
