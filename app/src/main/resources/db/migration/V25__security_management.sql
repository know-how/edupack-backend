-- ============================================================================
-- Edupack ERP - V25: Security management
-- ============================================================================
-- System password/session/2FA policy, per-user security profile, login
-- session registry, audit trail and password history.
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.security_policy (
    id                              BIGSERIAL PRIMARY KEY,
    active                          boolean DEFAULT true,
    created_by                      character varying(255),
    created_date                    timestamp(6) without time zone,
    deleted                         boolean DEFAULT false,
    last_modified_by                character varying(255),
    last_modified_date              timestamp(6) without time zone,
    version                         integer,
    session_timeout_minutes         integer DEFAULT 30,
    idle_timeout_minutes            integer DEFAULT 15,
    max_sessions_per_user           integer DEFAULT 5,
    max_failed_login_attempts       integer DEFAULT 5,
    lockout_minutes                 integer DEFAULT 15,
    password_min_length             integer DEFAULT 8,
    password_require_uppercase      boolean DEFAULT true,
    password_require_lowercase      boolean DEFAULT true,
    password_require_number         boolean DEFAULT true,
    password_require_special        boolean DEFAULT true,
    password_expiry_days            integer DEFAULT 90,
    password_history_count          integer DEFAULT 5,
    force_two_factor                boolean DEFAULT false,
    remember_me_enabled             boolean DEFAULT true,
    audit_retention_days            integer DEFAULT 365
);

CREATE TABLE IF NOT EXISTS public.user_security_profile (
    id                              BIGSERIAL PRIMARY KEY,
    active                          boolean DEFAULT true,
    created_by                      character varying(255),
    created_date                    timestamp(6) without time zone,
    deleted                         boolean DEFAULT false,
    last_modified_by                character varying(255),
    last_modified_date              timestamp(6) without time zone,
    version                         integer,
    user_id                         bigint NOT NULL,
    two_factor_enabled              boolean DEFAULT false,
    two_factor_secret               character varying(128),
    two_factor_confirmed_at         timestamp(6) without time zone,
    failed_login_attempts           integer DEFAULT 0,
    locked_until                    timestamp(6) without time zone,
    password_changed_at             timestamp(6) without time zone,
    must_change_password            boolean DEFAULT false,
    last_login_at                   timestamp(6) without time zone,
    last_login_ip                   character varying(64),
    last_login_user_agent           character varying(512)
);

CREATE TABLE IF NOT EXISTS public.security_session (
    id                              BIGSERIAL PRIMARY KEY,
    active                          boolean DEFAULT true,
    created_by                      character varying(255),
    created_date                    timestamp(6) without time zone,
    deleted                         boolean DEFAULT false,
    last_modified_by                character varying(255),
    last_modified_date              timestamp(6) without time zone,
    version                         integer,
    user_id                         bigint NOT NULL,
    session_id                      character varying(128) NOT NULL,
    ip_address                      character varying(64),
    user_agent                      character varying(512),
    last_seen_at                    timestamp(6) without time zone,
    expires_at                      timestamp(6) without time zone,
    revoked                         boolean DEFAULT false,
    revoked_at                      timestamp(6) without time zone,
    revoked_reason                  character varying(255)
);

CREATE TABLE IF NOT EXISTS public.security_audit_log (
    id                              BIGSERIAL PRIMARY KEY,
    active                          boolean DEFAULT true,
    created_by                      character varying(255),
    created_date                    timestamp(6) without time zone,
    deleted                         boolean DEFAULT false,
    last_modified_by                character varying(255),
    last_modified_date              timestamp(6) without time zone,
    version                         integer,
    user_id                         bigint,
    username                        character varying(128),
    event_type                      character varying(80) NOT NULL,
    severity                        character varying(24) NOT NULL DEFAULT 'INFO',
    ip_address                      character varying(64),
    user_agent                      character varying(512),
    details                         text,
    occurred_at                     timestamp(6) without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS public.password_history (
    id                              BIGSERIAL PRIMARY KEY,
    active                          boolean DEFAULT true,
    created_by                      character varying(255),
    created_date                    timestamp(6) without time zone,
    deleted                         boolean DEFAULT false,
    last_modified_by                character varying(255),
    last_modified_date              timestamp(6) without time zone,
    version                         integer,
    user_id                         bigint NOT NULL,
    password_hash                   character varying(255) NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_user_security_profile_user
    ON public.user_security_profile (user_id);
CREATE UNIQUE INDEX IF NOT EXISTS uk_security_session_session_id
    ON public.security_session (session_id);
CREATE INDEX IF NOT EXISTS idx_security_session_user ON public.security_session (user_id);
CREATE INDEX IF NOT EXISTS idx_security_audit_occurred ON public.security_audit_log (occurred_at);
CREATE INDEX IF NOT EXISTS idx_security_audit_user ON public.security_audit_log (user_id);
CREATE INDEX IF NOT EXISTS idx_password_history_user ON public.password_history (user_id);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_user_security_profile_user') THEN
        ALTER TABLE public.user_security_profile
            ADD CONSTRAINT fk_user_security_profile_user
            FOREIGN KEY (user_id) REFERENCES public.users (id) ON DELETE CASCADE;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_security_session_user') THEN
        ALTER TABLE public.security_session
            ADD CONSTRAINT fk_security_session_user
            FOREIGN KEY (user_id) REFERENCES public.users (id) ON DELETE CASCADE;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_security_audit_user') THEN
        ALTER TABLE public.security_audit_log
            ADD CONSTRAINT fk_security_audit_user
            FOREIGN KEY (user_id) REFERENCES public.users (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_password_history_user') THEN
        ALTER TABLE public.password_history
            ADD CONSTRAINT fk_password_history_user
            FOREIGN KEY (user_id) REFERENCES public.users (id) ON DELETE CASCADE;
    END IF;
END $$;

INSERT INTO public.security_policy (
    id, active, deleted,
    session_timeout_minutes, idle_timeout_minutes, max_sessions_per_user,
    max_failed_login_attempts, lockout_minutes,
    password_min_length, password_require_uppercase, password_require_lowercase,
    password_require_number, password_require_special,
    password_expiry_days, password_history_count,
    force_two_factor, remember_me_enabled, audit_retention_days
)
SELECT 1, true, false, 30, 15, 5, 5, 15, 8, true, true, true, true, 90, 5, false, true, 365
WHERE NOT EXISTS (SELECT 1 FROM public.security_policy WHERE id = 1);
