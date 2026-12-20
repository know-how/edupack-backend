package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Models.Enums.StudyMode;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CurriculumSeeder {

    private final SeedContext context;
    private final SeedHelpers helpers;
    private final CurriculumProgramRepository programRepository;
    private final CurriculumCourseRepository courseRepository;

    public void seed() {
        HumanResourceSubDepartment sub = helpers.findSubDepartment("ACA-CUR");
        HumanResourceEmployee instructor = context.getLecturers().isEmpty()
                ? context.getPanelEmployees().get("ACA") : context.getLecturers().get(0);

        context.getProgrammes().put("BSC-CS", ensureProgramme("BSC-CS", "Bachelor of Science in Computer Science",
                "4 years", StudyMode.CONVECTIONAL, "Undergraduate computer science degree", sub));
        context.getProgrammes().put("BCOM-ACC", ensureProgramme("BCOM-ACC", "Bachelor of Commerce in Accounting",
                "4 years", StudyMode.CONVECTIONAL, "Undergraduate accounting degree", sub));
        context.getProgrammes().put("BCOM-BM", ensureProgramme("BCOM-BM", "Bachelor of Business Management",
                "3 years", StudyMode.PARALLEL, "Business management degree", sub));
        context.getProgrammes().put("BED", ensureProgramme("BED", "Bachelor of Education",
                "4 years", StudyMode.BLOCK_RELEASE, "Teacher education degree", sub));

        seedCourses("BSC-CS", instructor, new String[][]{
                {"CS101", "Programming Fundamentals"}, {"CS102", "Discrete Mathematics"},
                {"CS201", "Data Structures and Algorithms"}, {"CS202", "Database Systems"},
                {"CS301", "Operating Systems"}, {"CS302", "Software Engineering"}});
        seedCourses("BCOM-ACC", instructor, new String[][]{
                {"ACC101", "Principles of Accounting"}, {"ACC102", "Business Economics"},
                {"ACC201", "Financial Accounting"}, {"ACC202", "Management Accounting"},
                {"ACC301", "Auditing and Assurance"}});
        seedCourses("BCOM-BM", instructor, new String[][]{
                {"BM101", "Principles of Management"}, {"BM102", "Marketing Management"},
                {"BM201", "Organisational Behaviour"}, {"BM301", "Strategic Management"}});
        seedCourses("BED", instructor, new String[][]{
                {"ED101", "Foundations of Education"}, {"ED102", "Educational Psychology"},
                {"ED201", "Curriculum Development"}, {"ED301", "Teaching Practice"}});

        int totalCourses = context.getCoursesByProgramme().values().stream().mapToInt(List::size).sum();
        log.info("[demo-seed] Curriculum: {} programmes, {} courses", context.getProgrammes().size(), totalCourses);
    }

    private CurriculumProgram ensureProgramme(String code, String name, String duration, StudyMode mode,
                                              String description, HumanResourceSubDepartment subDepartment) {
        return programRepository.findByCode(code).orElseGet(() -> {
            CurriculumProgram program = new CurriculumProgram();
            program.setCode(code);
            program.setName(name);
            program.setDuration(duration);
            program.setStudyMode(mode);
            program.setDescription(description);
            program.setSubDepartment(subDepartment);
            return programRepository.save(program);
        });
    }

    private void seedCourses(String programmeCode, HumanResourceEmployee instructor, String[][] definitions) {
        CurriculumProgram program = context.getProgrammes().get(programmeCode);
        List<CurriculumCourse> created = new ArrayList<>();
        for (String[] def : definitions) {
            CurriculumCourse course = new CurriculumCourse();
            course.setCurriculumProgram(program);
            course.setInstructor(instructor);
            course.setCode(def[0]);
            course.setTitle(def[1]);
            course.setDescription(def[1] + " - " + programmeCode);
            course.setSyllabus("Semester syllabus for " + def[1]);
            created.add(courseRepository.save(course));
        }
        context.getCoursesByProgramme().put(programmeCode, created);
    }
}
