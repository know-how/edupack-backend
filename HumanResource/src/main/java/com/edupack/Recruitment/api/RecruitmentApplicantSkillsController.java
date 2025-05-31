package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantSkill;
import com.edupack.Recruitment.context.services.RecruitmentApplicantSkillsService;
import com.edupack.Recruitment.context.services.commands.CreateSkills;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantSkillsController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantSkillsService recruitmentApplicantSkillsService;


    public RecruitmentApplicantSkillsController(RecruitmentApplicantSkillsService recruitmentApplicantSkillsService) {
        this.recruitmentApplicantSkillsService = recruitmentApplicantSkillsService;
    }


    @PostMapping("/create-applicant-skill")
    @Operation(summary = "Create Job applicant skill")
    public RecruitmentApplicantSkill createApplicantExperience(@RequestBody CreateSkills createSkills) {
        return recruitmentApplicantSkillsService.create(createSkills);
    }

    @PutMapping("/update-applicant-skill/{skillId}")
    @Operation(summary = "Update job applicant experience")
    public RecruitmentApplicantSkill updateExperience(@RequestBody CreateSkills updateSkills, @PathVariable long skillId) {
        updateSkills.setId(skillId);
        return recruitmentApplicantSkillsService.update(updateSkills);
    }

    @DeleteMapping("/delete-experience/{skillId}")
    @Operation(summary = "Permanently Delete skill")
    public RecruitmentApplicantSkill delete(@PathVariable long skillId) {
        recruitmentApplicantSkillsService.delete(skillId);
        return null;
    }

    @DeleteMapping("/soft-delete-education/{skillId}")
    @Operation(summary = "Delete applicant skill")
    public RecruitmentApplicantSkill softDelete(@PathVariable long skillId) {
        recruitmentApplicantSkillsService.pseudoDelete(skillId);
        return null;
    }
}
 