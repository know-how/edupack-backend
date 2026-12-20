-- ============================================================================
-- V77: Password change request workflow + enterprise audit, health and downtime
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.password_change_request (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    tenant_id bigint DEFAULT 1,
    user_id bigint,
    username character varying(128) NOT NULL,
    email character varying(255),
    reason character varying(1000),
    status character varying(40) NOT NULL DEFAULT 'PENDING_CONFIRMATION',
    requires_two_factor boolean DEFAULT false,
    confirmed_at timestamp without time zone,
    approved_at timestamp without time zone,
    approved_by character varying(128),
    rejected_at timestamp without time zone,
    rejection_reason character varying(1000),
    otp_code character varying(32),
    otp_expires_at timestamp without time zone,
    otp_used_at timestamp without time zone,
    completed_at timestamp without time zone,
    cancelled_at timestamp without time zone,
    password_changed boolean DEFAULT false
);
CREATE INDEX IF NOT EXISTS idx_password_change_request_user ON public.password_change_request(user_id, status);
CREATE INDEX IF NOT EXISTS idx_password_change_request_status ON public.password_change_request(status, created_date);

CREATE TABLE IF NOT EXISTS public.system_health_check (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    tenant_id bigint DEFAULT 1,
    status character varying(20) NOT NULL DEFAULT 'UP',
    checked_at timestamp without time zone NOT NULL DEFAULT now(),
    response_time_ms bigint DEFAULT 0,
    details character varying(1000),
    source character varying(80) DEFAULT 'SCHEDULER'
);
CREATE INDEX IF NOT EXISTS idx_system_health_check_checked ON public.system_health_check(checked_at DESC);

CREATE TABLE IF NOT EXISTS public.system_downtime (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    tenant_id bigint DEFAULT 1,
    started_at timestamp without time zone NOT NULL,
    ended_at timestamp without time zone,
    duration_seconds bigint DEFAULT 0,
    reason character varying(1000),
    detected_by character varying(80) DEFAULT 'SCHEDULER',
    resolved boolean DEFAULT false
);

CREATE INDEX IF NOT EXISTS idx_system_downtime_started ON public.system_downtime(started_at DESC);

ALTER TABLE public.security_audit_log ADD COLUMN IF NOT EXISTS module character varying(120);
ALTER TABLE public.security_audit_log ADD COLUMN IF NOT EXISTS action character varying(255);
ALTER TABLE public.security_audit_log ADD COLUMN IF NOT EXISTS http_method character varying(12);
ALTER TABLE public.security_audit_log ADD COLUMN IF NOT EXISTS request_path character varying(512);
ALTER TABLE public.security_audit_log ADD COLUMN IF NOT EXISTS status_code integer;
ALTER TABLE public.security_audit_log ADD COLUMN IF NOT EXISTS duration_ms bigint;
ALTER TABLE public.security_audit_log ADD COLUMN IF NOT EXISTS outcome character varying(30);
ALTER TABLE public.security_audit_log ADD COLUMN IF NOT EXISTS resource_id character varying(120);
CREATE INDEX IF NOT EXISTS idx_security_audit_occurred ON public.security_audit_log(occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_security_audit_module ON public.security_audit_log(module);
