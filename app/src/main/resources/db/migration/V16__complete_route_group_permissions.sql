-- Completes the route-based permission schema for databases that applied the
-- first revision of V15. All statements are idempotent.

DROP TABLE IF EXISTS public.user_authority;
DROP TABLE IF EXISTS public.group_authority;
DROP TABLE IF EXISTS public.role_authorities;
DROP TABLE IF EXISTS public.authority_route;
DROP TABLE IF EXISTS public.authority;

ALTER TABLE public.users DROP COLUMN IF EXISTS user_group_id CASCADE;
ALTER TABLE public.users DROP COLUMN IF EXISTS role_id CASCADE;
DROP TABLE IF EXISTS public.role;

ALTER TABLE public.route ADD COLUMN IF NOT EXISTS method character varying(16);
UPDATE public.route SET method = 'GET' WHERE method IS NULL;
ALTER TABLE public.route ALTER COLUMN method SET NOT NULL;
ALTER TABLE public.route DROP CONSTRAINT IF EXISTS uk_route_method_path;
ALTER TABLE public.route ADD CONSTRAINT uk_route_method_path UNIQUE (method, path);

CREATE TABLE IF NOT EXISTS public.user_group_route (
    user_group_id bigint NOT NULL,
    route_id bigint NOT NULL,
    CONSTRAINT user_group_route_pkey PRIMARY KEY (user_group_id, route_id),
    CONSTRAINT fk_user_group_route_group FOREIGN KEY (user_group_id) REFERENCES public.user_group(id),
    CONSTRAINT fk_user_group_route_route FOREIGN KEY (route_id) REFERENCES public.route(id)
);

CREATE TABLE IF NOT EXISTS public.user_groups (
    user_id bigint NOT NULL,
    user_group_id bigint NOT NULL,
    CONSTRAINT user_groups_pkey PRIMARY KEY (user_id, user_group_id),
    CONSTRAINT fk_user_groups_user FOREIGN KEY (user_id) REFERENCES public.users(id),
    CONSTRAINT fk_user_groups_user_group FOREIGN KEY (user_group_id) REFERENCES public.user_group(id)
);

-- Drop the legacy enum-seeded modules; the startup sync recreates them from
-- the live API surface. This also clears routes via the FK cascade.
TRUNCATE TABLE public.system_module RESTART IDENTITY CASCADE;
TRUNCATE TABLE public.route RESTART IDENTITY CASCADE;
