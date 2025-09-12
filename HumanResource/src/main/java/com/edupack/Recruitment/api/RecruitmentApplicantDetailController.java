package com.edupack.Recruitment.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.services.commands.CreateEducation;
import com.edupack.Recruitment.context.services.commands.CreateExperience;
import com.edupack.Recruitment.context.services.commands.CreateSkills;
import com.edupack.commons.enums.Gender;
import com.edupack.enums.MaritalStatus;
import com.edupack.enums.EmploymentStatus;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import com.edupack.enums.Title;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Collection;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 20/2/2023
 */
@RestController
@Tag(name= "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantDetailController {
    /* Created by knowhow on 20/2/2023 */

    private final ObjectMapper objectMapper;

    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;
    @Value("${upload.directory}") // from application.properties
    private String uploadDir;

    public RecruitmentApplicantDetailController(ObjectMapper objectMapper, RecruitmentApplicantDetailService recruitmentApplicantDetailService) {
        this.objectMapper = objectMapper;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
    }

    /*Job Categories*/
    @PostMapping(value = "/create-applicant-details", consumes = {"multipart/form-data"})
    @Operation(summary = "Create Job applicant details")
    public ResponseEntity<RecruitmentApplicantDetail> createApplicantDetails(
            @RequestParam("title") String title,
            @RequestParam("gender") String gender,
            @RequestParam("maritalStatus") String maritalStatus,
            @RequestParam("firstname") String firstname,
            @RequestParam(value = "middlename", required = false) String middlename,
            @RequestParam("lastname") String lastname,
            @RequestParam("email") String email,
            @RequestParam("phoneNumber") String phoneNumber,
            @RequestParam("nationalId") String nationalId,
            @RequestParam("nationality") String nationality,
            @RequestParam("dateOfBirth") String dateOfBirth,
            @RequestParam("address") String address,
            @RequestParam(value = "educations", required = false) String educations,
            @RequestParam(value = "skills", required = false) String skills,
            @RequestParam(value = "experiences", required = false) String experiences,
            @RequestParam(value = "vacant", required = true) Long vacant,
            @RequestParam("resume") MultipartFile file
    ) {

        CreateApplicant createApplicantDetails = new CreateApplicant();
        try {
            createApplicantDetails.setTitle(Title.valueOf(title.split("\"")[1]));
            createApplicantDetails.setGender(Gender.valueOf(gender.split("\"")[1]));
            createApplicantDetails.setMaritalStatus(MaritalStatus.valueOf(maritalStatus.split("\"")[1]));
            createApplicantDetails.setFirstname(firstname);
            createApplicantDetails.setMiddlename(middlename);
            createApplicantDetails.setLastname(lastname);
            createApplicantDetails.setEmail(email);
            createApplicantDetails.setPhoneNumber(phoneNumber);
            createApplicantDetails.setNationalId(nationalId);
            createApplicantDetails.setNationality(nationality);

            createApplicantDetails.setDateOfBirth(LocalDate.parse(dateOfBirth.split(",")[0]));
            createApplicantDetails.setAddress(address);
            createApplicantDetails.setVacant(vacant);


            if(educations != null){
                createApplicantDetails.setEducations(objectMapper.readValue(educations,  objectMapper.getTypeFactory().constructCollectionType(List.class, CreateEducation.class)));
            }
            if(skills != null){
                createApplicantDetails.setSkills(objectMapper.readValue(skills, objectMapper.getTypeFactory().constructCollectionType(List.class, CreateSkills.class)));
            }
            if(experiences != null){
                createApplicantDetails.setExperiences(objectMapper.readValue(experiences, objectMapper.getTypeFactory().constructCollectionType(List.class, CreateExperience.class)));
            }

            createApplicantDetails.setEmploymentStatus(EmploymentStatus.NEW_APPLICANT);

            if (file != null && !file.isEmpty()) {
                try {
                    String originalFilename = file.getOriginalFilename();
                    String fileExtension = "";
                    if(originalFilename != null && originalFilename.contains(".")){
                        fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                    }
                    String newFileName = UUID.randomUUID().toString() + fileExtension;
                    Path  targetPath = Paths.get(uploadDir + File.separator + "resumes" + File.separator + newFileName);
                    //Ensure directory exists
                    Path targetDir = targetPath.getParent();
                    if(Files.notExists(targetDir)){
                        Files.createDirectories(targetDir);
                    }

                    Files.copy(file.getInputStream(), targetPath);
                    createApplicantDetails.setResume(targetPath.toString());
                } catch (IOException e) {
                    return  new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
                }

            }
            return new ResponseEntity<>(recruitmentApplicantDetailService.create(createApplicantDetails), HttpStatus.CREATED);

        } catch (Exception ex){
            System.out.println(ex);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PutMapping("/update-applicant-details/{applicantId}")
    @Operation(summary ="Update job applicant details")
    public RecruitmentApplicantDetail updateApplicantDetails(@RequestBody CreateApplicant updateApplicant, @PathVariable long applicantId) {
        updateApplicant.setId(applicantId);
        return recruitmentApplicantDetailService.update(updateApplicant);
    }

    @GetMapping("/apply-for-vacant/{applicantId}/{vacantId}")
    @Operation(summary = "Apply for a job")
    public RecruitmentApplicantDetail applyingForVacant(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApplicantDetailService.applyForManagerVacant(applicantId, vacantId);
    }

    @GetMapping("/all-applicants")
    @Operation(summary = "Get all applicant")
    public Collection<RecruitmentApplicantDetail> getAllApplicant (){
        return recruitmentApplicantDetailService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-applicants-pageable")
    @Operation(summary = "Get All Applicants Pageable")
    public Page<RecruitmentApplicantDetail> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  recruitmentApplicantDetailService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @DeleteMapping("/delete-applicant/{applicantId}")
    @Operation(summary = "Permanently Delete applicant")
    public void delete(@PathVariable long applicantId) {
        recruitmentApplicantDetailService.delete(applicantId);
    }

    @DeleteMapping("/soft-delete-category/{applicantId}")
    @Operation(summary = "Delete applicant")
    public void softDelete(@PathVariable long applicantId) {
        recruitmentApplicantDetailService.pseudoDelete(applicantId);
    }
}
 