package com.edupack.projects.services;

import com.edupack.projects.Models.ProjectsDetails;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;
import com.edupack.projects.services.commands.CreateProject;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.projects.services
 * @Date 22/7/2023
 */
@Service
public interface ProjectsDetailesService extends DomainService<ProjectsDetails, CreateProject,CreateProject> {
}
