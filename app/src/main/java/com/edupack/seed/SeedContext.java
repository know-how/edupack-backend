package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantStageApprover;
import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.propertymanagement.Model.PropertyDetail;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.user.model.User;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mutable state shared between the modular demo-data seeders for one run.
 */
@Component
@Getter
public class SeedContext {

    public static final String PASSWORD = "10Mazero!";
    public static final String MARKER_USERNAME = "finance.manager@edupack.local";

    @Setter
    private Campus mainCampus;
    @Setter
    private Campus cityCampus;
    @Setter
    private AssetLocation mainLocation;
    @Setter
    private AssetLocation cityLocation;
    @Setter
    private CostCenter mainCostCenter;
    @Setter
    private PropertyDetail oldGatehouse;

    private final Map<String, UserGroup> groups = new HashMap<>();
    private final Map<String, HumanResourceEmployee> panelEmployees = new LinkedHashMap<>();
    private final Map<String, HumanResourceEmployee> hiredEmployees = new LinkedHashMap<>();
    private final List<HumanResourceEmployee> lecturers = new ArrayList<>();
    private final Map<String, CurriculumProgram> programmes = new LinkedHashMap<>();
    private final Map<String, List<CurriculumCourse>> coursesByProgramme = new LinkedHashMap<>();
    private final Map<Long, AdmissionProgram> admissionPrograms = new HashMap<>();
    private final List<AdmissionStudent> admittedStudents = new ArrayList<>();
    private final Map<String, User> studentUsers = new LinkedHashMap<>();
    private final List<User> staffUsers = new ArrayList<>();
    private final List<RecruitmentApplicantApprovalStage> recruitmentStages = new ArrayList<>();
    private final Map<Long, RecruitmentApplicantStageApprover> approverByStage = new HashMap<>();
}
