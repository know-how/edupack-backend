-- Permissions are now: module -> route (method + path) -> user group -> users.
-- Authorities, group authorities and user authorities are removed entirely.

DROP TABLE IF EXISTS public.user_authority;
DROP TABLE IF EXISTS public.group_authority;
DROP TABLE IF EXISTS public.role_authorities;
DROP TABLE IF EXISTS public.authority_route;
DROP TABLE IF EXISTS public.authority;

-- A route is now one API function; the permission sync repopulates modules and
-- routes from the live handler mappings on startup. Old module names were
-- seeded from the removed ModuleList enum, so they are cleared here.
TRUNCATE TABLE public.system_module RESTART IDENTITY CASCADE;

ALTER TABLE public.route DROP CONSTRAINT IF EXISTS uk_f3lgs2qk7xiov4gauscue1r7a;
ALTER TABLE public.route ADD COLUMN IF NOT EXISTS method character varying(16);
UPDATE public.route SET method = 'GET' WHERE method IS NULL;
ALTER TABLE public.route ALTER COLUMN method SET NOT NULL;
TRUNCATE TABLE public.route RESTART IDENTITY CASCADE;
ALTER TABLE public.route DROP CONSTRAINT IF EXISTS uk_route_method_path;
ALTER TABLE public.route ADD CONSTRAINT uk_route_method_path UNIQUE (method, path);

-- Groups own routes directly (unidirectional @OneToMany).
CREATE TABLE IF NOT EXISTS public.user_group_route (
    user_group_id bigint NOT NULL,
    route_id bigint NOT NULL,
    CONSTRAINT user_group_route_pkey PRIMARY KEY (user_group_id, route_id),
    CONSTRAINT fk_user_group_route_group FOREIGN KEY (user_group_id) REFERENCES public.user_group(id),
    CONSTRAINT fk_user_group_route_route FOREIGN KEY (route_id) REFERENCES public.route(id)
);

-- Users can now belong to many groups.
CREATE TABLE IF NOT EXISTS public.user_groups (
    user_id bigint NOT NULL,
    user_group_id bigint NOT NULL,
    CONSTRAINT user_groups_pkey PRIMARY KEY (user_id, user_group_id),
    CONSTRAINT fk_user_groups_user FOREIGN KEY (user_id) REFERENCES public.users(id),
    CONSTRAINT fk_user_groups_user_group FOREIGN KEY (user_group_id) REFERENCES public.user_group(id)
);

INSERT INTO public.user_groups (user_id, user_group_id)
SELECT id, user_group_id
FROM public.users
WHERE user_group_id IS NOT NULL
ON CONFLICT DO NOTHING;

ALTER TABLE public.users DROP COLUMN IF EXISTS user_group_id CASCADE;

-- Roles are no longer a permission source.
ALTER TABLE public.users DROP COLUMN IF EXISTS role_id CASCADE;
DROP TABLE IF EXISTS public.role;
