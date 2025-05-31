package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantCertificates;
import com.edupack.Recruitment.context.services.RecruitmentApplicantCertificatesService;
import com.edupack.Recruitment.context.services.commands.CreateApplicantCertificates;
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
public class RecruitmentApplicantCertificatesController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantCertificatesService recruitmentApplicantCertificatesService;

    public RecruitmentApplicantCertificatesController(RecruitmentApplicantCertificatesService recruitmentApplicantCertificatesService) {
        this.recruitmentApplicantCertificatesService = recruitmentApplicantCertificatesService;
    }

    @PostMapping("/create-applicant-certificates")
    @Operation(summary = "Create Job applicant certificates")
    public RecruitmentApplicantCertificates createApplicantCertificates(@RequestBody CreateApplicantCertificates createApplicantCertificates) {
        return recruitmentApplicantCertificatesService.create(createApplicantCertificates);
    }

    @PutMapping("/update-applicant-certificates/{certificateId}")
    @Operation(summary = "Update job applicant certificates")
    public RecruitmentApplicantCertificates updateCertificates(@RequestBody CreateApplicantCertificates updateApplicantCertificates, @PathVariable long certificateId) {
        updateApplicantCertificates.setId(certificateId);
        return recruitmentApplicantCertificatesService.update(updateApplicantCertificates);
    }

    @DeleteMapping("/delete-certificate/{certificateId}")
    @Operation(summary = "Permanently Delete applicant")
    public RecruitmentApplicantCertificates delete(@PathVariable long certificateId) {
        recruitmentApplicantCertificatesService.delete(certificateId);
        return null;
    }

    @DeleteMapping("/soft-delete-certificate/{certificateId}")
    @Operation(summary = "Delete applicant certificate")
    public RecruitmentApplicantCertificates softDelete(@PathVariable long certificateId) {
        recruitmentApplicantCertificatesService.pseudoDelete(certificateId);
        return null;
    }
}
 