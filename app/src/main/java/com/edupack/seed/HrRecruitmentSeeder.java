package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Hr.context.Models.HumanResourceDesignation;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.Repositories.HumanResourceDesignationRepository;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeGradeRepository;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantJobVacantStage;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantStageApprover;
import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.Models.RecruitmentJobCategory;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantApprovalStageRepository;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantInterview;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantDetailRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantInterviewRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantJobVacantStageRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantStageApproverRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentApprovalStageHistoryRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentJobCategoryRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentJobVacantRepository;
import com.edupack.Recruitment.context.services.RecruitmentEmployeeFromApplicantService;
import com.edupack.commons.enums.ApprovalStatus;
import com.edupack.commons.enums.Gender;
import com.edupack.enums.EmploymentStatus;
import com.edupack.enums.EmploymentType;
import com.edupack.enums.MaritalStatus;
import com.edupack.enums.Title;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.model.enums.UserSourceType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class HrRecruitmentSeeder {

    private final SeedContext context;
    private final SeedHelpers helpers;
    private final HumanResourceEmployeeGradeRepository gradeRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final HumanResourceDesignationRepository designationRepository;
    private final RecruitmentJobCategoryRepository jobCategoryRepository;
    private final RecruitmentJobVacantRepository jobVacantRepository;
    private final RecruitmentApplicantDetailRepository applicantRepository;
    private final RecruitmentApplicantApprovalStageRepository stageRepository;
    private final RecruitmentApplicantStageApproverRepository stageApproverRepository;
    private final RecruitmentApplicantJobVacantStageRepository applicantStageRepository;
    private final RecruitmentApprovalStageHistoryRepository historyRepository;
    private final RecruitmentEmployeeFromApplicantService recruitmentEmployeeService;
    private final RecruitmentApplicantInterviewRepository applicantInterviewRepository;

    private record VacancySpec(String designationTitle, RecruitmentJobCategory category, HumanResourceDepartment department,
                               HumanResourceSubDepartment subDepartment, HumanResourceSection section,
                               EmploymentType jobType, String hireGroup, String description) {
    }

    public void seed() {
        HumanResourceEmployeeGrade grade = ensureGrade("A1");
        ensureGrade("B1");
        ensureGrade("C1");

        HumanResourceDepartment adminDept = helpers.findDepartment("ADMIN");
        HumanResourceDepartment finDept = helpers.findDepartment("FIN");
        HumanResourceDepartment acaDept = helpers.findDepartment("ACA");
        HumanResourceDepartment fltDept = helpers.findDepartment("FLT");
        HumanResourceDepartment prcDept = helpers.findDepartment("PRC");
        HumanResourceDepartment itsDept = helpers.findDepartment("ITS");
        HumanResourceSubDepartment hrSub = helpers.findSubDepartment("ADM-HR");
        HumanResourceSubDepartment finSub = helpers.findSubDepartment("FIN-GL");
        HumanResourceSubDepartment acaSub = helpers.findSubDepartment("ACA-CUR");
        HumanResourceSubDepartment fltSub = helpers.findSubDepartment("FLT-OPS");
        HumanResourceSubDepartment prcSub = helpers.findSubDepartment("PRC-OPS");
        HumanResourceSubDepartment itsSub = helpers.findSubDepartment("ITS-SYS");
        HumanResourceSection hrSection = helpers.findSection("ADM-HR-REC");
        HumanResourceSection finSection = helpers.findSection("FIN-GL-ACC");
        HumanResourceSection acaSection = helpers.findSection("ACA-CUR-DEV");
        HumanResourceSection fltSection = helpers.findSection("FLT-MNT");
        HumanResourceSection prcSection = helpers.findSection("PRC-PO");
        HumanResourceSection itsSection = helpers.findSection("ITS-SET");

        HumanResourceDesignation hrManagerDes = ensureDesignation("Human Resources Manager", grade, "Heads recruitment and HR operations");
        HumanResourceDesignation finManagerDes = ensureDesignation("Finance Manager", grade, "Heads finance and accounting");
        HumanResourceDesignation academicDeanDes = ensureDesignation("Academic Dean", grade, "Heads academic programmes");
        HumanResourceDesignation opsManagerDes = ensureDesignation("Operations Manager", grade, "Heads fleet and operations");
        HumanResourceDesignation registrarDes = ensureDesignation("Registrar", grade, "Heads admissions and student records");

        HumanResourceEmployee hrManager = createPanelEmployee("EC-PANEL-01", "Rudo", "Ncube", Title.MS, Gender.FEMALE,
                "hr.manager@edupack.local", "63-100001-A-01", adminDept, hrSub, hrSection, hrManagerDes, "0771000101");
        HumanResourceEmployee finManager = createPanelEmployee("EC-PANEL-02", "Tendai", "Moyo", Title.MR, Gender.MALE,
                "finance.manager@edupack.local", "63-100002-A-02", finDept, finSub, finSection, finManagerDes, "0771000102");
        HumanResourceEmployee academicDean = createPanelEmployee("EC-PANEL-03", "Farai", "Mutasa", Title.DR, Gender.MALE,
                "academic.dean@edupack.local", "63-100003-A-03", acaDept, acaSub, acaSection, academicDeanDes, "0771000103");
        HumanResourceEmployee opsManager = createPanelEmployee("EC-PANEL-04", "Tapiwa", "Zhou", Title.MR, Gender.MALE,
                "ops.manager@edupack.local", "63-100004-A-04", fltDept, fltSub, fltSection, opsManagerDes, "0771000104");
        HumanResourceEmployee registrar = createPanelEmployee("EC-PANEL-05", "Chipo", "Dube", Title.MS, Gender.FEMALE,
                "registrar@edupack.local", "63-100005-A-05", adminDept, hrSub, hrSection, registrarDes, "0771000105");
        context.getPanelEmployees().put("HR", hrManager);
        context.getPanelEmployees().put("FIN", finManager);
        context.getPanelEmployees().put("ACA", academicDean);
        context.getPanelEmployees().put("OPS", opsManager);
        context.getPanelEmployees().put("REG", registrar);

        context.getStaffUsers().add(helpers.ensureUser(hrManager.getEmail(), hrManager.getEmail(),
                context.getGroups().get("HR_STAFF"), UserSourceType.EMPLOYEE, hrManager.getId(), context.getMainCampus()));
        context.getStaffUsers().add(helpers.ensureUser(finManager.getEmail(), finManager.getEmail(),
                context.getGroups().get("FINANCE_STAFF"), UserSourceType.EMPLOYEE, finManager.getId(), context.getMainCampus()));
        context.getStaffUsers().add(helpers.ensureUser(academicDean.getEmail(), academicDean.getEmail(),
                context.getGroups().get("ACADEMIC_STAFF"), UserSourceType.EMPLOYEE, academicDean.getId(), context.getMainCampus()));
        context.getStaffUsers().add(helpers.ensureUser(opsManager.getEmail(), opsManager.getEmail(),
                context.getGroups().get("FLEET_OFFICER"), UserSourceType.EMPLOYEE, opsManager.getId(), context.getCityCampus()));
        context.getStaffUsers().add(helpers.ensureUser(registrar.getEmail(), registrar.getEmail(),
                context.getGroups().get("ACADEMIC_STAFF"), UserSourceType.EMPLOYEE, registrar.getId(), context.getMainCampus()));

        RecruitmentJobCategory catFinance = ensureJobCategory("Finance", "Finance and accounting roles");
        RecruitmentJobCategory catHr = ensureJobCategory("Human Resources", "HR and administration roles");
        RecruitmentJobCategory catAcademic = ensureJobCategory("Academic", "Lecturing and academic roles");
        RecruitmentJobCategory catFleet = ensureJobCategory("Fleet & Transport", "Drivers and transport roles");
        RecruitmentJobCategory catProcurement = ensureJobCategory("Procurement", "Procurement and supply chain roles");
        RecruitmentJobCategory catIt = ensureJobCategory("Information Technology", "IT support and systems roles");

        String[] stageNames = {"Screening", "Shortlisting", "Interview", "Reference Checks", "Final Approval"};
        HumanResourceEmployee[] approvers = {registrar, hrManager, academicDean, finManager, opsManager};
        for (int i = 0; i < stageNames.length; i++) {
            int priority = i + 1;
            RecruitmentApplicantApprovalStage stage = stageRepository.findByPriority(priority)
                    .orElseGet(() -> {
                        RecruitmentApplicantApprovalStage created = new RecruitmentApplicantApprovalStage();
                        created.setName(stageNames[priority - 1]);
                        created.setPriority(priority);
                        return stageRepository.save(created);
                    });
            context.getRecruitmentStages().add(stage);
            HumanResourceEmployee approver = approvers[i];
            RecruitmentApplicantStageApprover stageApprover = stageApproverRepository
                    .findByApprover_IdAndStage_Id(approver.getId(), stage.getId())
                    .orElseGet(() -> {
                        RecruitmentApplicantStageApprover created = new RecruitmentApplicantStageApprover();
                        created.setApprover(approver);
                        created.setStage(stage);
                        return stageApproverRepository.save(created);
                    });
            context.getApproverByStage().put(stage.getId(), stageApprover);
        }

        Map<String, VacancySpec> specs = new LinkedHashMap<>();
        specs.put("FIN_OFFICER", new VacancySpec("Finance Officer", catFinance, finDept, finSub, finSection,
                EmploymentType.PERMENANT, "FINANCE_STAFF", "Manage daily finance operations and reconciliations"));
        specs.put("ACCOUNTANT", new VacancySpec("Accountant", catFinance, finDept, finSub, finSection,
                EmploymentType.PERMENANT, "FINANCE_STAFF", "Prepare management accounts and financial reports"));
        specs.put("HR_OFFICER", new VacancySpec("Human Resources Officer", catHr, adminDept, hrSub, hrSection,
                EmploymentType.PERMENANT, "HR_STAFF", "Support recruitment, onboarding and employee records"));
        specs.put("LECTURER", new VacancySpec("Lecturer", catAcademic, acaDept, acaSub, acaSection,
                EmploymentType.CONTRACT, "ACADEMIC_STAFF", "Deliver lectures and assess students"));
        specs.put("DRIVER", new VacancySpec("Driver", catFleet, fltDept, fltSub, fltSection,
                EmploymentType.PERMENANT, "FLEET_OFFICER", "Operate and maintain fleet vehicles"));
        specs.put("PROCUREMENT_OFFICER", new VacancySpec("Procurement Officer", catProcurement, prcDept, prcSub, prcSection,
                EmploymentType.PERMENANT, "PROCUREMENT_STAFF", "Run requisitions, RFQs and purchase orders"));
        specs.put("IT_SUPPORT", new VacancySpec("IT Support Officer", catIt, itsDept, itsSub, itsSection,
                EmploymentType.PERMENANT, "IT_STAFF", "Provide first line ICT support"));
        specs.put("SYSTEMS_ADMIN", new VacancySpec("Systems Administrator", catIt, itsDept, itsSub, itsSection,
                EmploymentType.CONTRACT, "IT_STAFF", "Administer servers and business systems"));

        Map<String, RecruitmentJobVacant> vacancies = new LinkedHashMap<>();
        for (Map.Entry<String, VacancySpec> entry : specs.entrySet()) {
            VacancySpec spec = entry.getValue();
            HumanResourceDesignation designation = ensureDesignation(spec.designationTitle(), grade, spec.description());
            RecruitmentJobVacant vacant = new RecruitmentJobVacant();
            vacant.setDesignation(designation);
            vacant.setCategory(spec.category());
            vacant.setSubDepartment(spec.subDepartment());
            vacant.setSection(spec.section());
            vacant.setOpeningDate(LocalDate.now().minusDays(15));
            vacant.setClosingDate(LocalDate.now().plusDays(15));
            vacant.setRequired("LECTURER".equals(entry.getKey()) ? 2 : 1);
            vacant.setDescription(spec.description());
            vacant.setDepartmentRequest(false);
            vacant.setJobType(spec.jobType());
            vacancies.put(entry.getKey(), jobVacantRepository.save(vacant));
        }

        int employeeSequence = 1;
        int candidateSequence = 0;
        for (String key : List.of("FIN_OFFICER", "HR_OFFICER", "LECTURER", "DRIVER", "PROCUREMENT_OFFICER")) {
            VacancySpec spec = specs.get(key);
            RecruitmentJobVacant vacant = vacancies.get(key);
            candidateSequence++;
            RecruitmentApplicantDetail applicant = createApplicant(vacant, candidateSequence,
                    key.equals("LECTURER") ? "Tendai Lecturer" : "Graduate Candidate", candidateSequence % 2 == 0 ? Gender.FEMALE : Gender.MALE);
            advanceApplicant(applicant, vacant, context.getRecruitmentStages().size(), ApprovalStatus.APPROVED, "Successful candidate");
            if ("LECTURER".equals(key)) {
                recordInterview(applicant, vacant, panelEmployees().get("ACA"));
            }
            HumanResourceEmployee employee = hireApplicant(applicant, vacant, "EC-2026-" + String.format("%03d", employeeSequence++));
            context.getHiredEmployees().put(key + "_1", employee);
            if ("LECTURER".equals(key)) {
                context.getLecturers().add(employee);
            }
            User user = helpers.ensureUser(employee.getEmail(), employee.getEmail(),
                    context.getGroups().get(spec.hireGroup()), UserSourceType.EMPLOYEE, employee.getId(),
                    "FLEET_OFFICER".equals(spec.hireGroup()) ? context.getCityCampus() : context.getMainCampus());
            context.getStaffUsers().add(user);
        }
        {
            VacancySpec spec = specs.get("LECTURER");
            RecruitmentJobVacant vacant = vacancies.get("LECTURER");
            candidateSequence++;
            RecruitmentApplicantDetail applicant = createApplicant(vacant, candidateSequence, "Ruvimbo Lecturer", Gender.FEMALE);
            advanceApplicant(applicant, vacant, context.getRecruitmentStages().size(), ApprovalStatus.APPROVED, "Successful candidate");
            recordInterview(applicant, vacant, panelEmployees().get("ACA"));
            HumanResourceEmployee employee = hireApplicant(applicant, vacant, "EC-2026-" + String.format("%03d", employeeSequence++));
            context.getHiredEmployees().put("LECTURER_2", employee);
            context.getLecturers().add(employee);
            context.getStaffUsers().add(helpers.ensureUser(employee.getEmail(), employee.getEmail(),
                    context.getGroups().get("ACADEMIC_STAFF"), UserSourceType.EMPLOYEE, employee.getId(), context.getCityCampus()));
        }

        for (String key : List.of("ACCOUNTANT", "IT_SUPPORT", "SYSTEMS_ADMIN")) {
            VacancySpec spec = specs.get(key);
            RecruitmentJobVacant vacant = vacancies.get(key);
            candidateSequence++;
            RecruitmentApplicantDetail rejected = createApplicant(vacant, candidateSequence, "Rejected Candidate", Gender.MALE);
            advanceApplicant(rejected, vacant, 1, ApprovalStatus.APPROVED, "Meets minimum requirements");
            recordRecruitmentStage(rejected, vacant, context.getRecruitmentStages().get(1), ApprovalStatus.REJECTED,
                    "Not successful at shortlisting");
            rejected.setEmploymentStatus(EmploymentStatus.DECLINED);
            applicantRepository.save(rejected);

            candidateSequence++;
            RecruitmentApplicantDetail inProgress = createApplicant(vacant, candidateSequence, "Shortlisted Candidate", Gender.FEMALE);
            advanceApplicant(inProgress, vacant, 2, ApprovalStatus.APPROVED, "Shortlisted");
            inProgress.setEmploymentStatus(EmploymentStatus.PROCESSED_TO_INTERVIEW);
            applicantRepository.save(inProgress);
        }
        for (String key : List.of("FIN_OFFICER", "LECTURER", "DRIVER")) {
            candidateSequence++;
            createApplicant(vacancies.get(key), candidateSequence, "New Applicant " + key, Gender.MALE);
        }
        log.info("[demo-seed] Recruitment: {} vacancies, {} applicants, {} hires",
                vacancies.size(), candidateSequence, context.getHiredEmployees().size());
    }

    private Map<String, HumanResourceEmployee> panelEmployees() {
        return context.getPanelEmployees();
    }

    private HumanResourceEmployeeGrade ensureGrade(String gradeName) {
        return gradeRepository.findAll().stream()
                .filter(g -> !g.isDeleted() && gradeName.equalsIgnoreCase(g.getGrade()))
                .findFirst()
                .orElseGet(() -> {
                    HumanResourceEmployeeGrade grade = new HumanResourceEmployeeGrade();
                    grade.setGrade(gradeName);
                    return gradeRepository.save(grade);
                });
    }

    private HumanResourceDesignation ensureDesignation(String title, HumanResourceEmployeeGrade grade, String description) {
        return designationRepository.findAll().stream()
                .filter(d -> !d.isDeleted() && title.equalsIgnoreCase(d.getTitle()))
                .findFirst()
                .orElseGet(() -> {
                    HumanResourceDesignation designation = new HumanResourceDesignation();
                    designation.setTitle(title);
                    designation.setDescription(description);
                    designation.setGrade(grade);
                    return designationRepository.save(designation);
                });
    }

    private RecruitmentJobCategory ensureJobCategory(String category, String description) {
        if (jobCategoryRepository.existsByCategory(category)) {
            return jobCategoryRepository.findAll().stream()
                    .filter(c -> !c.isDeleted() && category.equalsIgnoreCase(c.getCategory()))
                    .findFirst().orElseThrow();
        }
        RecruitmentJobCategory created = new RecruitmentJobCategory();
        created.setCategory(category);
        created.setDescription(description);
        return jobCategoryRepository.save(created);
    }

    private HumanResourceEmployee createPanelEmployee(String ecNumber, String firstname, String lastname, Title title,
                                                      Gender gender, String email, String nationalId,
                                                      HumanResourceDepartment department, HumanResourceSubDepartment subDepartment,
                                                      HumanResourceSection section, HumanResourceDesignation designation, String phone) {
        return employeeRepository.findByEcnumber(ecNumber).orElseGet(() -> {
            HumanResourceEmployee employee = new HumanResourceEmployee();
            employee.setEcnumber(ecNumber);
            employee.setFirstname(firstname);
            employee.setLastname(lastname);
            employee.setTitle(title);
            employee.setGender(gender);
            employee.setEmail(email);
            employee.setNationalId(nationalId);
            employee.setPhoneNumber(phone);
            employee.setDateOfBirth(LocalDate.of(1985, 5, 15));
            employee.setJoiningDate(LocalDate.of(2018, 1, 10));
            employee.setNationality("Zimbabwean");
            employee.setAddress("1 University Avenue, Harare");
            employee.setMaritalStatus(MaritalStatus.MARRIED);
            employee.setEmploymentStatus(EmploymentStatus.ACCEPTED);
            employee.setType(EmploymentType.PERMENANT);
            employee.setEnabled(true);
            employee.setDepartment(department);
            employee.setSubDepartment(subDepartment);
            employee.setSection(section);
            employee.setPosition(designation);
            return employeeRepository.save(employee);
        });
    }

    private RecruitmentApplicantDetail createApplicant(RecruitmentJobVacant vacant, int sequence, String name, Gender gender) {
        String[] parts = name.split(" ", 2);
        RecruitmentApplicantDetail applicant = new RecruitmentApplicantDetail();
        applicant.setFirstname(parts[0]);
        applicant.setLastname(parts.length > 1 ? parts[1] : "Candidate");
        applicant.setTitle(gender == Gender.FEMALE ? Title.MS : Title.MR);
        applicant.setGender(gender);
        applicant.setMaritalStatus(MaritalStatus.SINGLE);
        applicant.setDateOfBirth(LocalDate.of(1995, 3, 10).plusYears(sequence % 5));
        applicant.setNationality("Zimbabwean");
        applicant.setNationalId("63-" + String.format("%06d", 300000 + sequence) + "-C-" + String.format("%02d", sequence));
        String email = "candidate" + sequence + "@edupack.local";
        applicant.setEmail(email);
        applicant.setPhoneNumber("0761" + String.format("%06d", sequence));
        applicant.setAddress("Harare, Zimbabwe");
        applicant.setResume("/seed/resumes/candidate-" + sequence + ".pdf");
        applicant.setEmploymentStatus(EmploymentStatus.NEW_APPLICANT);
        applicant.setInterviewStatus("PENDING");
        applicant.setAiScore(60.0 + (sequence % 30));
        applicant.setVacancies(new ArrayList<>(List.of(vacant)));
        applicant = applicantRepository.save(applicant);

        RecruitmentApplicantJobVacantStage link = new RecruitmentApplicantJobVacantStage();
        link.setApplicantDetail(applicant);
        link.setVacant(vacant);
        link.setStage(context.getRecruitmentStages().get(0));
        applicantStageRepository.save(link);
        return applicant;
    }

    private void advanceApplicant(RecruitmentApplicantDetail applicant, RecruitmentJobVacant vacant, int upToPriority,
                                  ApprovalStatus finalOutcome, String comment) {
        int last = Math.min(upToPriority, context.getRecruitmentStages().size());
        for (int priority = 1; priority <= last; priority++) {
            RecruitmentApplicantApprovalStage stage = context.getRecruitmentStages().get(priority - 1);
            ApprovalStatus outcome = priority == last ? finalOutcome : ApprovalStatus.APPROVED;
            recordRecruitmentStage(applicant, vacant, stage, outcome,
                    priority == last ? comment : "Stage " + priority + " passed");
            if (outcome == ApprovalStatus.REJECTED) {
                break;
            }
        }
    }

    private void recordRecruitmentStage(RecruitmentApplicantDetail applicant, RecruitmentJobVacant vacant,
                                        RecruitmentApplicantApprovalStage stage, ApprovalStatus outcome, String comment) {
        RecruitmentApprovalStageHistory history = new RecruitmentApprovalStageHistory();
        history.setApplicant(applicant);
        history.setVacant(vacant);
        history.setStage(stage);
        history.setStageApprover(context.getApproverByStage().get(stage.getId()));
        history.setOutcome(outcome);
        history.setComment(comment);
        historyRepository.save(history);

        RecruitmentApplicantJobVacantStage link = applicantStageRepository.findFirstByApplicantDetailAndVacant(applicant, vacant)
                .orElseGet(() -> {
                    RecruitmentApplicantJobVacantStage created = new RecruitmentApplicantJobVacantStage();
                    created.setApplicantDetail(applicant);
                    created.setVacant(vacant);
                    return created;
                });
        if (outcome == ApprovalStatus.APPROVED) {
            RecruitmentApplicantApprovalStage next = stageRepository
                    .findFirstByPriorityGreaterThanOrderByPriorityAsc(stage.getPriority()).orElse(null);
            if (next != null) {
                link.setStage(next);
            }
        } else if (outcome == ApprovalStatus.RETURNED) {
            RecruitmentApplicantApprovalStage previous = stageRepository
                    .findFirstByPriorityLessThanOrderByPriorityDesc(stage.getPriority()).orElse(null);
            if (previous != null) {
                link.setStage(previous);
            }
        }
        applicantStageRepository.save(link);
    }

    private void recordInterview(RecruitmentApplicantDetail applicant, RecruitmentJobVacant vacant, HumanResourceEmployee interviewer) {
        applicant.setInterviewStatus("COMPLETED");
        applicantRepository.save(applicant);
        RecruitmentApplicantInterview interview = new RecruitmentApplicantInterview();
        interview.setApplicant(applicant);
        interview.setVacant(vacant);
        interview.setEmployee(interviewer);
        interview.setPersonalityScore(80);
        interview.setAppearanceScore(78);
        interview.setConfidenceScore(82);
        interview.setKnowledgeScore(88);
        interview.setNotes("Strong technical interview performance");
        interview.setPriority(com.edupack.enums.Priority.HIGHEST);
        applicantInterviewRepository.save(interview);
    }

    private HumanResourceEmployee hireApplicant(RecruitmentApplicantDetail applicant, RecruitmentJobVacant vacant, String ecNumber) {
        CreateEmployeeCommand command = recruitmentEmployeeService.convertToDto(applicant);
        command.setEcnumber(ecNumber);
        command.setMiddlename(applicant.getMiddlename());
        command.setType(vacant.getJobType());
        command.setDepartment(vacant.getSubDepartment().getDepartment().getId());
        command.setSubDepartment(vacant.getSubDepartment().getId());
        if (vacant.getSection() != null) {
            command.setSection(vacant.getSection().getId());
        }
        command.setPosition(vacant.getDesignation().getId());
        command.setEmploymentStatus(EmploymentStatus.ACCEPTED);
        HumanResourceEmployee employee = recruitmentEmployeeService.createEmployeeFromApplicant(command);
        employee.setEnabled(true);
        return employeeRepository.save(employee);
    }
}
