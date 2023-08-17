package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.models.RecruitmentApplicantCertificates;
import com.edupack.Recruitment.context.services.RecruitmentApplicantCertificatesService;
import com.edupack.Recruitment.context.services.commands.CreateApplicantCertificates;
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
public class RecruitmentApplicantCertificatesController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantCertificatesService recruitmentApplicantCertificatesService;

    public RecruitmentApplicantCertificatesController(RecruitmentApplicantCertificatesService recruitmentApplicantCertificatesService) {
        this.recruitmentApplicantCertificatesService = recruitmentApplicantCertificatesService;
    }

    @PostMapping("/create-applicant-certificates")
    @ApiOperation("Create Job applicant certificates")
    public RecruitmentApplicantCertificates createApplicantCertificates(@RequestBody CreateApplicantCertificates createApplicantCertificates) {
        return recruitmentApplicantCertificatesService.create(createApplicantCertificates);
    }

    @PutMapping("/update-applicant-certificates/{certificateId}")
    @ApiOperation("Update job applicant certificates")
    public RecruitmentApplicantCertificates updateCertificates(@RequestBody CreateApplicantCertificates updateApplicantCertificates, @PathVariable long certificateId) {
        updateApplicantCertificates.setId(certificateId);
        return recruitmentApplicantCertificatesService.update(updateApplicantCertificates);
    }

    @DeleteMapping("/delete-certificate/{certificateId}")
    @ApiOperation("Permanently Delete applicant")
    public RecruitmentApplicantCertificates delete(@PathVariable long certificateId) {
        recruitmentApplicantCertificatesService.delete(certificateId);
        return null;
    }

    @DeleteMapping("/soft-delete-certificate/{certificateId}")
    @ApiOperation("Delete applicant certificate")
    public RecruitmentApplicantCertificates softDelete(@PathVariable long certificateId) {
        recruitmentApplicantCertificatesService.pseudoDelete(certificateId);
        return null;
    }
}
 