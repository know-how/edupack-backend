package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.filemovement.Model.FileContent;
import com.edupack.filemovement.Model.FileDetail;
import com.edupack.filemovement.Model.FileHistory;
import com.edupack.filemovement.Model.FileRequest;
import com.edupack.filemovement.Model.FileTransfer;
import com.edupack.filemovement.Repositories.FileContentRepository;
import com.edupack.filemovement.Repositories.FileDetailRepository;
import com.edupack.filemovement.Repositories.FileHistoryRepository;
import com.edupack.filemovement.Repositories.FileRequestRepository;
import com.edupack.filemovement.Repositories.FileTransferRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.workspace.models.GrcComplianceRequirement;
import com.edupack.workspace.models.GrcRisk;
import com.edupack.workspace.models.ProjectMilestone;
import com.edupack.workspace.models.ProjectRisk;
import com.edupack.workspace.models.ProjectTask;
import com.edupack.workspace.models.ProjectWorkspace;
import com.edupack.workspace.repositories.GrcComplianceRepository;
import com.edupack.workspace.repositories.GrcRiskRepository;
import com.edupack.workspace.repositories.ProjectMilestoneRepository;
import com.edupack.workspace.repositories.ProjectRiskRepository;
import com.edupack.workspace.repositories.ProjectTaskRepository;
import com.edupack.workspace.repositories.ProjectWorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WorkspaceDemoSeeder {

    private final HumanResourceEmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final ProjectWorkspaceRepository projectWorkspaceRepository;
    private final ProjectTaskRepository projectTaskRepository;
    private final ProjectMilestoneRepository projectMilestoneRepository;
    private final ProjectRiskRepository projectRiskRepository;
    private final GrcRiskRepository grcRiskRepository;
    private final GrcComplianceRepository grcComplianceRepository;
    private final FileDetailRepository fileDetailRepository;
    private final FileContentRepository fileContentRepository;
    private final FileRequestRepository fileRequestRepository;
    private final FileTransferRepository fileTransferRepository;
    private final FileHistoryRepository fileHistoryRepository;

    public void seed() {
        seedProjects();
        seedGrc();
        seedFileMovement();
        log.info("[demo-seed] Workspace extras: projects/tasks/milestones/risks, GRC risk & compliance registers, file movement registry");
    }

    private void seedProjects() {
        if (projectWorkspaceRepository.count() > 0) {
            return;
        }
        List<HumanResourceEmployee> employees = employeeRepository.findAll();
        Long managerId = employees.isEmpty() ? null : employees.get(0).getId();
        Long finId = employees.size() > 1 ? employees.get(1).getId() : managerId;
        Long acaId = employees.size() > 2 ? employees.get(2).getId() : managerId;
        Long opsId = employees.size() > 3 ? employees.get(3).getId() : managerId;
        Long regId = employees.size() > 4 ? employees.get(4).getId() : managerId;
        String[][][] specs = {
                {{"PRJ-2026-001", "Student Information System Upgrade", "Modernise student records and portal integration", "IN_PROGRESS", "HIGH", "180000", "92000", "55"},
                        {"Requirement analysis and gap assessment", "COMPLETED", "HIGH", "100", "2026-01-15", "2026-02-10", "milestone"},
                        {"Design new student data model", "IN_PROGRESS", "HIGH", "65", "2026-02-11", "2026-03-20", "milestone"},
                        {"Build API integration layer", "IN_PROGRESS", "MEDIUM", "40", "2026-03-01", "2026-05-15", "task"},
                        {"User acceptance testing", "TODO", "MEDIUM", "0", "2026-05-16", "2026-06-30", "task"}},
                {{"PRJ-2026-002", "Campus Solar Installation", "Install 120kW rooftop solar arrays at Main Campus", "PLANNING", "HIGH", "320000", "45000", "15"},
                        {"Feasibility study and energy audit", "COMPLETED", "MEDIUM", "100", "2026-02-01", "2026-03-01", "milestone"},
                        {"Procurement of solar panels", "IN_PROGRESS", "HIGH", "30", "2026-03-02", "2026-04-30", "task"},
                        {"Installation and commissioning", "TODO", "HIGH", "0", "2026-05-01", "2026-08-31", "task"}},
                {{"PRJ-2026-003", "Library Digital Repository", "Digitise past examination papers and research outputs", "ON_HOLD", "MEDIUM", "60000", "12000", "20"},
                        {"Scanning and metadata capture", "IN_PROGRESS", "MEDIUM", "35", "2026-01-20", "2026-04-30", "task"},
                        {"Repository portal deployment", "TODO", "MEDIUM", "0", "2026-05-01", "2026-07-31", "milestone"}}
        };
        Long[] managers = {managerId, opsId, acaId};
        int pIndex = 0;
        for (String[][] spec : specs) {
            ProjectWorkspace project = new ProjectWorkspace();
            project.setProjectCode(spec[0][0]);
            project.setName(spec[0][1]);
            project.setDescription(spec[0][2]);
            project.setStatus(spec[0][3]);
            project.setPriority(spec[0][4]);
            project.setBudgetAmount(new BigDecimal(spec[0][5]));
            project.setSpentAmount(new BigDecimal(spec[0][6]));
            project.setProgress(Integer.parseInt(spec[0][7]));
            project.setHealth(pIndex == 2 ? "AT_RISK" : "ON_TRACK");
            project.setStartDate(LocalDate.of(2026, 1, 15));
            project.setEndDate(LocalDate.of(2026, 8, 31));
            project.setManagerEmployeeId(managers[pIndex % managers.length]);
            project.setDepartmentId((long) (pIndex + 1));
            project = projectWorkspaceRepository.save(project);

            for (int i = 1; i < spec.length; i++) {
                String[] item = spec[i];
                if ("milestone".equals(item[6])) {
                    ProjectMilestone milestone = new ProjectMilestone();
                    milestone.setProjectId(project.getId());
                    milestone.setTitle(item[0]);
                    milestone.setStatus(item[1]);
                    milestone.setProgress(Integer.parseInt(item[3]));
                    milestone.setDueDate(LocalDate.parse(item[5]));
                    milestone.setOwnerEmployeeId(managers[pIndex % managers.length]);
                    projectMilestoneRepository.save(milestone);
                } else {
                    ProjectTask task = new ProjectTask();
                    task.setProjectId(project.getId());
                    task.setTitle(item[0]);
                    task.setDescription(item[0] + " for " + project.getName());
                    task.setStatus(item[1]);
                    task.setPriority(item[2]);
                    task.setProgress(Integer.parseInt(item[3]));
                    task.setStartDate(LocalDate.parse(item[4]));
                    task.setDueDate(LocalDate.parse(item[5]));
                    task.setAssigneeEmployeeId(managers[(pIndex + i) % managers.length]);
                    projectTaskRepository.save(task);
                }
            }
            ProjectRisk risk = new ProjectRisk();
            risk.setProjectId(project.getId());
            risk.setTitle(pIndex == 0 ? "Vendor delivery delays" : (pIndex == 1 ? "Funding disbursement delay" : "Limited digitisation staffing"));
            risk.setCategory(pIndex == 1 ? "FINANCIAL" : "OPERATIONAL");
            risk.setLikelihood("MEDIUM");
            risk.setImpact(pIndex == 1 ? "HIGH" : "MEDIUM");
            risk.setRiskScore(pIndex == 1 ? 12 : 8);
            risk.setStatus("OPEN");
            risk.setOwnerEmployeeId(managers[pIndex % managers.length]);
            risk.setMitigationPlan(pIndex == 1 ? "Escalate to finance committee for phased funding" : "Agree milestone-based delivery schedule with vendor");
            projectRiskRepository.save(risk);
            pIndex++;
        }
    }

    private void seedGrc() {
        List<HumanResourceEmployee> employees = employeeRepository.findAll();
        if (grcRiskRepository.count() == 0) {
            String[][] risks = {
                    {"RISK-001", "Data privacy breach in student records", "Unauthorised access to personal student information", "DATA_PRIVACY", "MEDIUM", "HIGH", "Enforce role-based access and quarterly access reviews", "OPEN"},
                    {"RISK-002", "Late statutory fee remittance", "Failure to remit PAYE and pension contributions on time", "COMPLIANCE", "LOW", "HIGH", "Automate payroll remittance calendar with reminders", "OPEN"},
                    {"RISK-003", "Asset misappropriation", "Theft or misuse of movable university assets", "FRAUD", "MEDIUM", "HIGH", "Monthly asset verification and disposal approvals", "MITIGATED"},
                    {"RISK-004", "Examination paper leakage", "Compromise of examination integrity before sitting", "ACADEMIC", "LOW", "HIGH", "Secure storage and examiner confidentiality declarations", "OPEN"},
                    {"RISK-005", "Supplier delivery failure", "Critical supplier unable to fulfil procurement orders", "SUPPLY_CHAIN", "MEDIUM", "MEDIUM", "Dual sourcing for critical categories", "OPEN"}
            };
            int i = 0;
            for (String[] r : risks) {
                GrcRisk risk = new GrcRisk();
                risk.setRiskCode(r[0]);
                risk.setTitle(r[1]);
                risk.setDescription(r[2]);
                risk.setCategory(r[3]);
                risk.setLikelihood(r[4]);
                risk.setImpact(r[5]);
                int score = (r[4].equals("HIGH") ? 3 : r[4].equals("MEDIUM") ? 2 : 1) * (r[5].equals("HIGH") ? 3 : r[5].equals("MEDIUM") ? 2 : 1);
                risk.setRiskScore(score);
                risk.setStatus(r[7]);
                risk.setOwnerEmployeeId(employees.isEmpty() ? null : employees.get(i % employees.size()).getId());
                risk.setDepartmentId((long) (i + 1));
                risk.setMitigationPlan(r[6]);
                risk.setDueDate(LocalDate.now().plusMonths(2).plusDays(i * 5L));
                grcRiskRepository.save(risk);
                i++;
            }
        }
        if (grcComplianceRepository.count() == 0) {
            String[][] reqs = {
                    {"COMP-001", "Data Protection Act compliance", "Data Protection Act [Chapter 11:12]", "Maintain lawful basis and consent records for all student and staff personal data.", "COMPLIANT"},
                    {"COMP-002", "NSSA and PAYE remittance", "Income Tax Act & NSSA Act", "Remit employee statutory deductions by the 15th of the following month.", "PENDING"},
                    {"COMP-003", "Occupational safety compliance", "NSSA Occupational Safety and Health", "Conduct annual workplace safety audits and keep incident registers.", "PENDING"},
                    {"COMP-004", "Financial audit evidence", "Public Finance Management Act", "Retain supporting documentation for all payments and procurement transactions.", "COMPLIANT"},
                    {"COMP-005", "Academic quality assurance", "ZIMCHE Minimum Standards", "Maintain validated curricula, external examiner reports and moderation records.", "PENDING"}
            };
            int i = 0;
            for (String[] r : reqs) {
                GrcComplianceRequirement req = new GrcComplianceRequirement();
                req.setRequirementCode(r[0]);
                req.setTitle(r[1]);
                req.setRegulation(r[2]);
                req.setRequirementText(r[3]);
                req.setStatus(r[4]);
                req.setOwnerEmployeeId(employees.isEmpty() ? null : employees.get(i % employees.size()).getId());
                req.setDepartmentId((long) (i + 1));
                req.setDueDate(LocalDate.now().plusDays(20 + i * 10L));
                req.setEvidence("/seed/docs/grc/" + r[0].toLowerCase() + "-evidence.pdf");
                req.setLastReviewedDate(LocalDate.now().minusMonths(1));
                grcComplianceRepository.save(req);
                i++;
            }
        }
    }

    private void seedFileMovement() {
        List<User> users = userRepository.findAll();
        if (fileDetailRepository.count() == 0) {
            String[][] files = {
                    {"Council Minutes 2026", "MINUTES", "FM-2026-001", "Main Campus", "Minutes of University Council meetings"},
                    {"Student Admissions Records 2026", "STUDENT", "FM-2026-002", "Admissions Office", "Batch admission applications and offers"},
                    {"Procurement Tender File 2026", "PROCUREMENT", "FM-2026-003", "Procurement Office", "Tender documentation for annual supplies"},
                    {"Staff Personnel File - Academic", "HR", "FM-2026-004", "Human Resources", "Academic staff personnel records"},
                    {"Financial Statements 2026", "FINANCE", "FM-2026-005", "Finance Office", "Audited financial statements and journals"},
                    {"Asset Register 2026", "ASSET", "FM-2026-006", "Asset Management", "Fixed asset register and disposal schedules"},
                    {"Examination Papers 2026", "EXAM", "FM-2026-007", "Registry", "Confidential examination scripts and marking guides"},
                    {"Legal Agreements and Leases", "LEGAL", "FM-2026-008", "Legal Office", "Lease agreements and memoranda of understanding"}
            };
            List<FileDetail> saved = new ArrayList<>();
            for (String[] f : files) {
                FileDetail detail = new FileDetail();
                detail.setFileName(f[0]);
                detail.setFileType(f[1]);
                detail.setSerialNo(f[2]);
                detail.setDescription(f[3] + " - " + f[4]);
                detail.setStatus("AVAILABLE");
                saved.add(fileDetailRepository.save(detail));
            }
            int contentIndex = 1;
            for (FileDetail detail : saved) {
                FileContent content = new FileContent();
                content.setFileDetail(detail);
                content.setContent("Seeded content index for " + detail.getFileName());
                content.setPages(12.0 + contentIndex * 3);
                fileContentRepository.save(content);
                contentIndex++;
            }
            Long user1 = users.isEmpty() ? null : users.get(0).getId();
            Long user2 = users.size() > 1 ? users.get(1).getId() : user1;
            for (int i = 0; i < 3 && i < saved.size(); i++) {
                FileDetail detail = saved.get(i);
                detail.setStatus("ISSUED");
                detail.setIssuedTo(user2);
                fileDetailRepository.save(detail);

                FileRequest request = new FileRequest();
                request.setUserId(user2);
                request.setFileDetail(detail);
                request.setFileName(detail.getFileName());
                request.setFileType(detail.getFileType());
                request.setSerialNo(detail.getSerialNo());
                request.setDescription("Request to review " + detail.getFileName());
                request.setStatus(i == 0 ? "APPROVED" : "PENDING");
                request = fileRequestRepository.save(request);

                FileHistory history = new FileHistory();
                history.setFileDetail(detail);
                history.setFileRequest(request);
                history.setBorrowedBy(user2);
                history.setDateBorrowed(LocalDate.now().minusDays(i + 2));
                history.setIssuedBy("Registry Officer");
                history.setType(i == 0 ? "ISSUE" : "REQUEST");
                fileHistoryRepository.save(history);
            }
            for (int i = 3; i < 5 && i < saved.size(); i++) {
                FileTransfer transfer = new FileTransfer();
                transfer.setFileDetail(saved.get(i));
                transfer.setFromUser(user1);
                transfer.setToUser(user2);
                transfer.setTransferDate(LocalDate.now().plusDays(i - 3));
                transfer.setNotes("Transfer for audit review");
                transfer.setStatus(i == 3 ? "APPROVED" : "PENDING");
                fileTransferRepository.save(transfer);
            }
        }
    }
}
