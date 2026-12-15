-- ============================================================================
-- Edupack ERP - V59: Connected workspaces for GRC, Lecturer Portal,
-- Project Management and Student Portal
-- ============================================================================
-- Every register stores cross-module references (employee, department,
-- course, academic year, semester, campus, student/project) so the UI can
-- populate selectors from the owning module instead of duplicating lists.

-- ---------------------------------------------------------------------------
-- Governance, Risk & Compliance
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.grc_risk_register (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    risk_code           character varying(64) NOT NULL,
    title               character varying(255) NOT NULL,
    description         character varying(2000),
    category            character varying(80),
    likelihood          character varying(32),
    impact              character varying(32),
    risk_score          integer,
    status              character varying(32) DEFAULT 'OPEN',
    owner_employee_id   bigint,
    department_id       bigint,
    mitigation_plan     character varying(3000),
    due_date            date,
    CONSTRAINT uk_grc_risk_code UNIQUE (risk_code),
    CONSTRAINT fk_grc_risk_owner FOREIGN KEY (owner_employee_id)
        REFERENCES public.human_resource_employee (id) ON DELETE SET NULL,
    CONSTRAINT fk_grc_risk_department FOREIGN KEY (department_id)
        REFERENCES public.human_resource_department (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_grc_risk_owner ON public.grc_risk_register (owner_employee_id);
CREATE INDEX IF NOT EXISTS ix_grc_risk_department ON public.grc_risk_register (department_id);

CREATE TABLE IF NOT EXISTS public.grc_compliance_register (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    requirement_code    character varying(64) NOT NULL,
    title               character varying(255) NOT NULL,
    regulation          character varying(255),
    requirement_text    character varying(3000),
    owner_employee_id   bigint,
    department_id       bigint,
    due_date            date,
    status              character varying(32) DEFAULT 'PENDING',
    evidence            character varying(2000),
    last_reviewed_date  date,
    CONSTRAINT uk_grc_compliance_code UNIQUE (requirement_code),
    CONSTRAINT fk_grc_compliance_owner FOREIGN KEY (owner_employee_id)
        REFERENCES public.human_resource_employee (id) ON DELETE SET NULL,
    CONSTRAINT fk_grc_compliance_department FOREIGN KEY (department_id)
        REFERENCES public.human_resource_department (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_grc_compliance_owner ON public.grc_compliance_register (owner_employee_id);
CREATE INDEX IF NOT EXISTS ix_grc_compliance_department ON public.grc_compliance_register (department_id);

-- ---------------------------------------------------------------------------
-- Lecturer Portal
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.lecturer_profile (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    employee_id         bigint NOT NULL,
    staff_number        character varying(64),
    qualification       character varying(255),
    specialization      character varying(255),
    office              character varying(120),
    phone               character varying(64),
    max_weekly_hours    integer DEFAULT 20,
    status              character varying(32) DEFAULT 'ACTIVE',
    CONSTRAINT uk_lecturer_employee UNIQUE (employee_id),
    CONSTRAINT fk_lecturer_employee FOREIGN KEY (employee_id)
        REFERENCES public.human_resource_employee (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.lecturer_course_assignment (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    lecturer_id         bigint NOT NULL,
    course_id           bigint,
    academic_year_id    bigint,
    semester_id         bigint,
    campus_id           bigint,
    role                character varying(64) DEFAULT 'LECTURER',
    weekly_hours        integer DEFAULT 0,
    status              character varying(32) DEFAULT 'ACTIVE',
    CONSTRAINT fk_lecturer_assignment_profile FOREIGN KEY (lecturer_id)
        REFERENCES public.lecturer_profile (id) ON DELETE CASCADE,
    CONSTRAINT fk_lecturer_assignment_course FOREIGN KEY (course_id)
        REFERENCES public.curriculum_course (id) ON DELETE SET NULL,
    CONSTRAINT fk_lecturer_assignment_year FOREIGN KEY (academic_year_id)
        REFERENCES public.admission_academic_year (id) ON DELETE SET NULL,
    CONSTRAINT fk_lecturer_assignment_semester FOREIGN KEY (semester_id)
        REFERENCES public.admission_semester (id) ON DELETE SET NULL,
    CONSTRAINT fk_lecturer_assignment_campus FOREIGN KEY (campus_id)
        REFERENCES public.campus (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_lecturer_assignment_profile ON public.lecturer_course_assignment (lecturer_id);
CREATE INDEX IF NOT EXISTS ix_lecturer_assignment_course ON public.lecturer_course_assignment (course_id);

-- ---------------------------------------------------------------------------
-- Project Management
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.project_workspace (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    project_code        character varying(64) NOT NULL,
    name                character varying(255) NOT NULL,
    description         character varying(3000),
    status              character varying(32) DEFAULT 'PLANNING',
    priority            character varying(32) DEFAULT 'MEDIUM',
    start_date          date,
    end_date            date,
    manager_employee_id bigint,
    department_id       bigint,
    budget_amount       numeric(19,4) DEFAULT 0,
    spent_amount        numeric(19,4) DEFAULT 0,
    progress            integer DEFAULT 0,
    health              character varying(32) DEFAULT 'ON_TRACK',
    CONSTRAINT uk_project_workspace_code UNIQUE (project_code),
    CONSTRAINT fk_project_manager FOREIGN KEY (manager_employee_id)
        REFERENCES public.human_resource_employee (id) ON DELETE SET NULL,
    CONSTRAINT fk_project_department FOREIGN KEY (department_id)
        REFERENCES public.human_resource_department (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_project_manager ON public.project_workspace (manager_employee_id);
CREATE INDEX IF NOT EXISTS ix_project_department ON public.project_workspace (department_id);

CREATE TABLE IF NOT EXISTS public.project_task (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    project_id          bigint NOT NULL,
    title               character varying(255) NOT NULL,
    description         character varying(2000),
    assignee_employee_id bigint,
    status              character varying(32) DEFAULT 'TODO',
    priority            character varying(32) DEFAULT 'MEDIUM',
    start_date          date,
    due_date            date,
    progress            integer DEFAULT 0,
    CONSTRAINT fk_project_task_project FOREIGN KEY (project_id)
        REFERENCES public.project_workspace (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_task_assignee FOREIGN KEY (assignee_employee_id)
        REFERENCES public.human_resource_employee (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_project_task_project ON public.project_task (project_id);

CREATE TABLE IF NOT EXISTS public.project_milestone (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    project_id          bigint NOT NULL,
    title               character varying(255) NOT NULL,
    due_date            date,
    status              character varying(32) DEFAULT 'PENDING',
    progress            integer DEFAULT 0,
    owner_employee_id   bigint,
    CONSTRAINT fk_project_milestone_project FOREIGN KEY (project_id)
        REFERENCES public.project_workspace (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_milestone_owner FOREIGN KEY (owner_employee_id)
        REFERENCES public.human_resource_employee (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_project_milestone_project ON public.project_milestone (project_id);

CREATE TABLE IF NOT EXISTS public.project_risk (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    project_id          bigint NOT NULL,
    title               character varying(255) NOT NULL,
    category            character varying(80),
    likelihood          character varying(32),
    impact              character varying(32),
    risk_score          integer,
    status              character varying(32) DEFAULT 'OPEN',
    owner_employee_id   bigint,
    mitigation_plan     character varying(3000),
    CONSTRAINT fk_project_risk_project FOREIGN KEY (project_id)
        REFERENCES public.project_workspace (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_risk_owner FOREIGN KEY (owner_employee_id)
        REFERENCES public.human_resource_employee (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_project_risk_project ON public.project_risk (project_id);

-- ---------------------------------------------------------------------------
-- Student Portal
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.student_course_enrollment (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    student_id          bigint NOT NULL,
    course_id           bigint,
    academic_year_id    bigint,
    semester_id         bigint,
    campus_id           bigint,
    status              character varying(32) DEFAULT 'ENROLLED',
    grade               character varying(16),
    credits             integer DEFAULT 0,
    enrolled_date       date,
    CONSTRAINT fk_student_enrollment_student FOREIGN KEY (student_id)
        REFERENCES public.admission_student (id) ON DELETE CASCADE,
    CONSTRAINT fk_student_enrollment_course FOREIGN KEY (course_id)
        REFERENCES public.curriculum_course (id) ON DELETE SET NULL,
    CONSTRAINT fk_student_enrollment_year FOREIGN KEY (academic_year_id)
        REFERENCES public.admission_academic_year (id) ON DELETE SET NULL,
    CONSTRAINT fk_student_enrollment_semester FOREIGN KEY (semester_id)
        REFERENCES public.admission_semester (id) ON DELETE SET NULL,
    CONSTRAINT fk_student_enrollment_campus FOREIGN KEY (campus_id)
        REFERENCES public.campus (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_student_enrollment_student ON public.student_course_enrollment (student_id);
CREATE INDEX IF NOT EXISTS ix_student_enrollment_course ON public.student_course_enrollment (course_id);
