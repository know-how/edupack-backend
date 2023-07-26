package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.models.RecruitmentApplicantSkills;
import com.edupack.Recruitment.context.services.RecruitmentApplicantSkillsService;
import com.edupack.Recruitment.context.services.commands.CreateSkills;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */
@RestController
@Api("Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantSkillsController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantSkillsService recruitmentApplicantSkillsService;


    public RecruitmentApplicantSkillsController(RecruitmentApplicantSkillsService recruitmentApplicantSkillsService) {
        this.recruitmentApplicantSkillsService = recruitmentApplicantSkillsService;
    }


    @PostMapping("/create-applicant-skill")
    @ApiOperation("Create Job applicant skill")
    public RecruitmentApplicantSkills createApplicantExperience(@RequestBody CreateSkills createSkills) {
        return recruitmentApplicantSkillsService.create(createSkills);
    }

    @PutMapping("/update-applicant-skill/{skillId}")
    @ApiOperation("Update job applicant experience")
    public RecruitmentApplicantSkills updateExperience(@RequestBody CreateSkills updateSkills, @PathVariable long skillId) {
        updateSkills.setId(skillId);
        return recruitmentApplicantSkillsService.update(updateSkills);
    }

    @DeleteMapping("/delete-experience/{skillId}")
    @ApiOperation("Permanently Delete skill")
    public RecruitmentApplicantSkills delete(@PathVariable long skillId) {
        recruitmentApplicantSkillsService.delete(skillId);
        return null;
    }

    @DeleteMapping("/soft-delete-education/{skillId}")
    @ApiOperation("Delete applicant skill")
    public RecruitmentApplicantSkills softDelete(@PathVariable long skillId) {
        recruitmentApplicantSkillsService.pseudoDelete(skillId);
        return null;
    }
}
 