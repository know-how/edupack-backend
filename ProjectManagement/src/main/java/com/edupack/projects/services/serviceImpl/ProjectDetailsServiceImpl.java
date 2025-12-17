package com.edupack.projects.services.serviceImpl;

import com.edupack.projects.Models.ProjectsDetails;
import com.edupack.projects.Repositories.ProjectsDetailsRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import com.edupack.projects.services.ProjectsDetailsService;
import com.edupack.projects.services.commands.CreateProject;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.projects.services.serviceImpl
 * @Date 22/7/2023
 *
 */
@Service
@Slf4j
public class ProjectDetailsServiceImpl extends DomainServiceImpl<ProjectsDetails,CreateProject,CreateProject>
implements ProjectsDetailsService {
    private final ProjectsDetailsRepository projectsDetailsRepository;
    public ProjectDetailsServiceImpl(ProjectsDetailsRepository projectsDetailsRepository) {
        super(projectsDetailsRepository);
        this.projectsDetailsRepository =projectsDetailsRepository;
    }

    @Override
    public ProjectsDetails create(CreateProject createProject) {
        try{
            validate(createProject);
            if (projectsDetailsRepository.existsByCodeOrName(createProject.getCode(), createProject.getName())) {
                throw new InvalidRequestException("Project already exist");
            }

            val project = ProjectsDetails.fromCommand(createProject);

            return projectsDetailsRepository.save(project);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProjectsDetails update(CreateProject updateProject) {
        try{
            validate(updateProject);

            val projectExists = projectsDetailsRepository.existsByCodeAndIdIsNot(updateProject.getCode(), updateProject.getId());

            if(projectExists){
                throw new InvalidRequestException("Another project with same detailes already exists");
            }

            val project = findById(updateProject.getId());

            project.update(updateProject);

            return project;
        }catch(Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<ProjectsDetails> getEntityClass() {
        return null;
    }
    /* Created by knowhow on 22/7/2023 */
}
 