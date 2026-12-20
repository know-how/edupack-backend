package com.edupack.seed;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionSemesterRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.exammanagement.Models.ExamManagementExam;
import com.edupack.exammanagement.Models.ExamManagementExamAttempt;
import com.edupack.exammanagement.Models.ExamManagementOption;
import com.edupack.exammanagement.Models.ExamManagementQuestion;
import com.edupack.exammanagement.Models.ExamManagementStudentAnswer;
import com.edupack.exammanagement.Models.enums.ExamAttemptStatus;
import com.edupack.exammanagement.Models.enums.ExamStatus;
import com.edupack.exammanagement.Models.enums.ExamType;
import com.edupack.exammanagement.Models.enums.QuestionType;
import com.edupack.exammanagement.Repositories.ExamManagementExamAttemptRepository;
import com.edupack.exammanagement.Repositories.ExamManagementExamRepository;
import com.edupack.exammanagement.Repositories.ExamManagementOptionRepository;
import com.edupack.exammanagement.Repositories.ExamManagementQuestionRepository;
import com.edupack.exammanagement.Repositories.ExamManagementStudentAnswerRepository;
import com.edupack.examinationboardmanagement.Models.EBMAcademicMisconductCase;
import com.edupack.examinationboardmanagement.Models.EBMAppeal;
import com.edupack.examinationboardmanagement.Models.EBMBoardDecision;
import com.edupack.examinationboardmanagement.Models.EBMExaminationBoardMeeting;
import com.edupack.examinationboardmanagement.Models.EBMExceptionalCircumstance;
import com.edupack.examinationboardmanagement.Models.EBMExternalExaminer;
import com.edupack.examinationboardmanagement.Models.EBMExternalExaminerReport;
import com.edupack.examinationboardmanagement.Models.EBMInternalModerationReport;
import com.edupack.examinationboardmanagement.Models.EBMModuleMarkSubmission;
import com.edupack.examinationboardmanagement.Models.EBMStudentResult;
import com.edupack.examinationboardmanagement.Models.enums.AppealStatus;
import com.edupack.examinationboardmanagement.Models.enums.DecisionType;
import com.edupack.examinationboardmanagement.Models.enums.ExceptionalCircumstanceStatus;
import com.edupack.examinationboardmanagement.Models.enums.ExternalExaminerReportStatus;
import com.edupack.examinationboardmanagement.Models.enums.MarkType;
import com.edupack.examinationboardmanagement.Models.enums.MeetingStatus;
import com.edupack.examinationboardmanagement.Models.enums.MisconductPenalty;
import com.edupack.examinationboardmanagement.Models.enums.MisconductStatus;
import com.edupack.examinationboardmanagement.Models.enums.ReportStatus;
import com.edupack.examinationboardmanagement.Models.enums.ResultStatus;
import com.edupack.examinationboardmanagement.Models.enums.SubmissionStatus;
import com.edupack.examinationboardmanagement.Repositories.EBMAcademicMisconductCaseRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMAppealRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMBoardDecisionRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMExaminationBoardMeetingRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMExceptionalCircumstanceRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMExternalExaminerReportRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMExternalExaminerRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMInternalModerationReportRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMModuleMarkSubmissionRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMStudentResultRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExamBoardDemoSeeder {

    private final CurriculumCourseRepository courseRepository;
    private final AdmissionStudentRepository studentRepository;
    private final AdmissionSemesterRepository semesterRepository;
    private final UserRepository userRepository;
    private final ExamManagementExamRepository examRepository;
    private final ExamManagementQuestionRepository questionRepository;
    private final ExamManagementOptionRepository optionRepository;
    private final ExamManagementExamAttemptRepository attemptRepository;
    private final ExamManagementStudentAnswerRepository answerRepository;
    private final EBMExaminationBoardMeetingRepository meetingRepository;
    private final EBMExternalExaminerRepository externalExaminerRepository;
    private final EBMExternalExaminerReportRepository externalReportRepository;
    private final EBMInternalModerationReportRepository moderationReportRepository;
    private final EBMModuleMarkSubmissionRepository markSubmissionRepository;
    private final EBMBoardDecisionRepository boardDecisionRepository;
    private final EBMStudentResultRepository studentResultRepository;
    private final EBMAppealRepository appealRepository;
    private final EBMExceptionalCircumstanceRepository exceptionalRepository;
    private final EBMAcademicMisconductCaseRepository misconductRepository;

    public void seed() {
        List<CurriculumCourse> courses = courseRepository.findAll().stream()
                .filter(c -> !c.isDeleted()).sorted((a, b) -> Long.compare(a.getId(), b.getId())).toList();
        List<AdmissionStudent> students = studentRepository.findByDeletedIsFalseOrderByIdDesc();
        List<User> users = userRepository.findAll();
        if (courses.isEmpty()) {
            return;
        }
        User admin = users.stream().filter(u -> "admin".equalsIgnoreCase(u.getUsername())).findFirst()
                .orElse(users.isEmpty() ? null : users.get(0));
        User examiner = users.stream().filter(u -> "academic.dean@edupack.local".equalsIgnoreCase(u.getEmail())).findFirst().orElse(admin);
        seedExams(courses, students);
        if (meetingRepository.count() == 0) {
            seedExamBoard(courses, students, admin, examiner);
        }
        log.info("[demo-seed] Exams & EBM: {} exams, {} questions, {} attempts, {} board meetings, {} mark submissions, {} results",
                examRepository.count(), questionRepository.count(), attemptRepository.count(), meetingRepository.count(),
                markSubmissionRepository.count(), studentResultRepository.count());
    }

    private void seedExams(List<CurriculumCourse> courses, List<AdmissionStudent> students) {
        if (examRepository.count() > 0) {
            return;
        }
        String[] titles = {"Mid-Semester Examination", "Final Examination", "Practical Assessment"};
        ExamStatus[] statuses = {ExamStatus.COMPLETED, ExamStatus.SCHEDULED, ExamStatus.SCHEDULED};
        ExamType[] types = {ExamType.MULTIPLE_CHOICE, ExamType.TRUE_FALSE, ExamType.SHORT_ANSWER};
        List<ExamManagementExam> exams = new ArrayList<>();
        for (int i = 0; i < Math.min(3, courses.size()); i++) {
            CurriculumCourse course = courses.get(i);
            ExamManagementExam exam = new ExamManagementExam();
            exam.setTitle(titles[i] + " - " + course.getCode());
            exam.setDescription("Seeded " + titles[i].toLowerCase() + " for " + course.getTitle());
            LocalDate date = i == 0 ? LocalDate.now().minusDays(14) : LocalDate.now().plusDays(7 + i * 7L);
            exam.setStartTime(LocalDateTime.of(date, java.time.LocalTime.of(9, 0)));
            exam.setEndTime(LocalDateTime.of(date, java.time.LocalTime.of(11, 0)));
            exam.setDurationMinutes(120);
            exam.setTotalMarks(100);
            exam.setCourse(course);
            exam.setStatus(statuses[i]);
            exam.setExamType(types[i]);
            exam.setDocumentUrl("/seed/docs/exams/" + course.getCode() + "-paper-" + (i + 1) + ".pdf");
            exam.setDeleted(false);
            exam.setActive(true);
            exam = examRepository.save(exam);
            exams.add(exam);

            if (i == 0) {
                ExamManagementQuestion q1 = new ExamManagementQuestion();
                q1.setQuestionText("Which of the following best describes the main topic covered in " + course.getTitle() + "?");
                q1.setQuestionType(QuestionType.MULTIPLE_CHOICE);
                q1.setMarks(10);
                q1.setExam(exam);
                q1.setDeleted(false);
                q1.setActive(true);
                q1 = questionRepository.save(q1);
                String[] opts = {"Core foundational principles", "Unrelated administrative policy", "Only historical dates"};
                List<ExamManagementOption> savedOpts = new ArrayList<>();
                for (int o = 0; o < opts.length; o++) {
                    ExamManagementOption option = new ExamManagementOption();
                    option.setOptionText(opts[o]);
                    option.setCorrect(o == 0);
                    option.setQuestion(q1);
                    option.setDeleted(false);
                    option.setActive(true);
                    savedOpts.add(optionRepository.save(option));
                }
                ExamManagementQuestion q2 = new ExamManagementQuestion();
                q2.setQuestionText("Explain one practical application of the concepts studied in this module.");
                q2.setQuestionType(QuestionType.SHORT_ANSWER);
                q2.setMarks(15);
                q2.setExam(exam);
                q2.setDeleted(false);
                q2.setActive(true);
                q2 = questionRepository.save(q2);

                if (!students.isEmpty()) {
                    for (int s = 0; s < Math.min(3, students.size()); s++) {
                        AdmissionStudent student = students.get(s);
                        ExamManagementExamAttempt attempt = new ExamManagementExamAttempt();
                        attempt.setStudent(student);
                        attempt.setExam(exam);
                        attempt.setStartTime(exam.getStartTime().plusMinutes(s * 3L));
                        attempt.setEndTime(exam.getEndTime().minusMinutes(10 + s * 5L));
                        attempt.setScore(72 + s * 7);
                        attempt.setAttemptNumber(1);
                        attempt.setStatus(ExamAttemptStatus.GRADED);
                        attempt.setDeleted(false);
                        attempt.setActive(true);
                        attempt = attemptRepository.save(attempt);

                        ExamManagementStudentAnswer answer = new ExamManagementStudentAnswer();
                        answer.setExamAttempt(attempt);
                        answer.setQuestion(q1);
                        answer.setSelectedOption(savedOpts.get(0));
                        answer.setAnswerText(opts[0]);
                        answer.setIsCorrect(true);
                        answer.setMarksAwarded(10);
                        answer.setDeleted(false);
                        answer.setActive(true);
                        answerRepository.save(answer);

                        ExamManagementStudentAnswer answer2 = new ExamManagementStudentAnswer();
                        answer2.setExamAttempt(attempt);
                        answer2.setQuestion(q2);
                        answer2.setAnswerText("Applied theory to solve a workplace problem with supporting examples.");
                        answer2.setIsCorrect(true);
                        answer2.setMarksAwarded(12);
                        answer2.setDeleted(false);
                        answer2.setActive(true);
                        answerRepository.save(answer2);
                    }
                }
            }
        }
    }

    private void seedExamBoard(List<CurriculumCourse> courses, List<AdmissionStudent> students, User admin, User examiner) {
        EBMExaminationBoardMeeting meeting = new EBMExaminationBoardMeeting();
        meeting.setTitle("Semester 1 2026 Examination Board");
        meeting.setMeetingDateTime(LocalDateTime.now().plusDays(3).withHour(10).withMinute(0));
        meeting.setLocation("Senate Boardroom, Main Campus");
        meeting.setAgenda("Review provisional results, moderation reports, external examiner findings, appeals and misconduct cases.");
        meeting.setChairperson(admin);
        meeting.setStatus(MeetingStatus.SCHEDULED);
        meeting.setMinutes("Board will consider all moderation reports and confirm final results.");
        meeting.setDeleted(false);
        meeting.setActive(true);
        meeting = meetingRepository.save(meeting);

        EBMExaminationBoardMeeting pastMeeting = new EBMExaminationBoardMeeting();
        pastMeeting.setTitle("Special Examination Board - Resits");
        pastMeeting.setMeetingDateTime(LocalDateTime.now().minusDays(20).withHour(14).withMinute(0));
        pastMeeting.setLocation("Senate Boardroom, Main Campus");
        pastMeeting.setAgenda("Consider resit results and progression decisions.");
        pastMeeting.setChairperson(admin);
        pastMeeting.setStatus(MeetingStatus.CONCLUDED);
        pastMeeting.setMinutes("Progression decisions approved for 18 students; 2 referred to appeals.");
        pastMeeting.setDeleted(false);
        pastMeeting.setActive(true);
        pastMeeting = meetingRepository.save(pastMeeting);

        EBMExternalExaminer external = new EBMExternalExaminer();
        external.setDeleted(false);
        external.setActive(true);
        external = externalExaminerRepository.save(external);
        String[] reports = {"External examiner report: standards are appropriate and marking is consistent.", "External examiner recommends more formative feedback in first-year modules."};
        for (int i = 0; i < Math.min(2, courses.size()); i++) {
            EBMExternalExaminerReport report = new EBMExternalExaminerReport();
            report.setEbmExternalExaminer(external);
            report.setCurriculumCourse(courses.get(i));
            report.setReportContent(reports[i]);
            report.setSubmissionDate(LocalDateTime.now().minusDays(9 - i * 2L));
            report.setStatus(i == 0 ? ExternalExaminerReportStatus.ACKNOWLEDGED : ExternalExaminerReportStatus.SUBMITTED);
            report.setAcknowledgementDate(i == 0 ? LocalDateTime.now().minusDays(5) : null);
            report.setDeleted(false);
            report.setActive(true);
            externalReportRepository.save(report);

            EBMInternalModerationReport moderation = new EBMInternalModerationReport();
            moderation.setCurriculumCourse(courses.get(i));
            moderation.setModerator(examiner);
            moderation.setComments("Sample scripts moderated; marks scaled within approved tolerances.");
            moderation.setAdjustmentsRecommended(i == 0);
            moderation.setAdjustmentDetails(i == 0 ? "Added 2 marks to questions with ambiguous wording." : "No adjustments required.");
            moderation.setReportDate(LocalDateTime.now().minusDays(7 - i));
            moderation.setStatus(i == 0 ? ReportStatus.APPROVED_BY_BOARD : ReportStatus.AWAITING_BOARD);
            moderation.setDeleted(false);
            moderation.setActive(true);
            moderationReportRepository.save(moderation);
        }

        List<EBMBoardDecision> decisions = new ArrayList<>();
        if (!students.isEmpty()) {
            int sCount = Math.min(6, students.size());
            for (int s = 0; s < sCount; s++) {
                AdmissionStudent student = students.get(s);
                CurriculumCourse course = courses.get(s % courses.size());
                double raw = 58 + (s * 5) % 30;
                EBMModuleMarkSubmission submission = new EBMModuleMarkSubmission();
                submission.setCurriculumCourse(course);
                submission.setStudent(student);
                submission.setExaminer(examiner);
                submission.setRawMark(raw);
                submission.setModeratedMark(raw + 1.5);
                submission.setMarkType(MarkType.FINAL_COMBINED);
                submission.setSubmissionDate(LocalDateTime.now().minusDays(12 - s));
                submission.setStatus(s < 4 ? SubmissionStatus.APPROVED_BY_BOARD : SubmissionStatus.MODERATED);
                submission.setDeleted(false);
                submission.setActive(true);
                markSubmissionRepository.save(submission);
            }
        }
        EBMBoardDecision decision = new EBMBoardDecision();
        decision.setMeeting(pastMeeting);
        decision.setDecisionType(DecisionType.MARK_APPROVAL);
        decision.setCourse(courses.get(0));
        decision.setStudent(students.isEmpty() ? null : students.get(0));
        decision.setDecisionDetails("Provisional marks approved and published to student portal.");
        decision.setOlddMark(64.0);
        decision.setNewdMark(65.5);
        decision.setDecisionDate(LocalDateTime.now().minusDays(18));
        decision.setRecordedBy(admin);
        decision.setDeleted(false);
        decision.setActive(true);
        decision = boardDecisionRepository.save(decision);
        decisions.add(decision);

        AdmissionSemester semester = semesterRepository.findAll().stream().findFirst().orElse(null);
        if (!students.isEmpty()) {
            for (int s = 0; s < Math.min(4, students.size()); s++) {
                AdmissionStudent student = students.get(s);
                CurriculumCourse course = courses.get(s % courses.size());
                double mark = 55 + (s * 9) % 40;
                EBMStudentResult result = new EBMStudentResult();
                result.setStudent(student);
                result.setCurriculumCourse(course);
                result.setSemester(semester);
                result.setFinalMark(mark);
                result.setGrade(mark >= 75 ? "A" : mark >= 65 ? "B" : mark >= 55 ? "C" : "D");
                result.setPassed(mark >= 50);
                result.setResultStatus(s < 3 ? ResultStatus.FINAL : ResultStatus.PROVISIONAL);
                result.setPublicationDate(LocalDateTime.now().minusDays(15 - s));
                result.setBoardDecision(s == 0 ? decision : null);
                result.setDeleted(false);
                result.setActive(true);
                studentResultRepository.save(result);
            }

            EBMAppeal appeal = new EBMAppeal();
            appeal.setStudent(students.get(0));
            appeal.setOriginaBoardDecision(decision);
            appeal.setGroundsForAppeal("Request for re-mark of final examination script due to possible addition error.");
            appeal.setSupportingDocuments("/seed/docs/ebm/appeal-grounds-001.pdf");
            appeal.setStatus(AppealStatus.PENDING_BOARD_REVIEW);
            appeal.setCommitteeRecommendation("Recommend re-mark by independent examiner.");
            appeal.setFinalDecision("Pending board review");
            appeal.setDecisionDate(null);
            appeal.setDeleted(false);
            appeal.setActive(true);
            appealRepository.save(appeal);

            EBMExceptionalCircumstance circumstance = new EBMExceptionalCircumstance();
            circumstance.setStudent(students.get(1 % students.size()));
            circumstance.setReason("Medical emergency during examination week with hospital documentation.");
            circumstance.setSupportingDocumentation("/seed/docs/ebm/medical-certificate.pdf");
            circumstance.setSubmissionDate(LocalDateTime.now().minusDays(8));
            circumstance.setExceptionalCircumstanceStatus(ExceptionalCircumstanceStatus.RECOMMENDED_TO_BOARD);
            circumstance.setCommitteeRecommendation("Deferred examination approved subject to board ratification.");
            circumstance.setDecisionDate(null);
            circumstance.setDeleted(false);
            circumstance.setActive(true);
            exceptionalRepository.save(circumstance);

            EBMAcademicMisconductCase misconduct = new EBMAcademicMisconductCase();
            misconduct.setStudent(students.get(2 % students.size()));
            misconduct.setCurriculumCourse(courses.get(0));
            misconduct.setAllegedInfraction("Unauthorised material found at examination desk.");
            misconduct.setEvidence("/seed/docs/ebm/misconduct-evidence.pdf");
            misconduct.setReportingDate(LocalDateTime.now().minusDays(11));
            misconduct.setReportedBy(examiner);
            misconduct.setMisconductStatus(MisconductStatus.APPROVED_PENALTY);
            misconduct.setCommitteeRecommendation("Written warning and resit required.");
            misconduct.setBoardDecision("Penalty approved by board.");
            misconduct.setPenaltyApplied(MisconductPenalty.WARNING);
            misconduct.setDecisionDate(LocalDateTime.now().minusDays(5));
            misconduct.setDeleted(false);
            misconduct.setActive(true);
            misconductRepository.save(misconduct);
        }
    }
}
