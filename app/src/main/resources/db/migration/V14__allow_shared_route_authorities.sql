-- A route (path) is shared by one authority per HTTP method, e.g. GET and POST
-- on /v1/admissions/programs are separate function permissions under the same
-- module. The old UNIQUE(route_id) forced one authority per route and broke
-- the module permission sync, so it is dropped. Row uniqueness is naturally
-- enforced by the (authority_id, route_id) pairs.
ALTER TABLE public.authority_route
    DROP CONSTRAINT IF EXISTS uk_fqtrabfoc26234sq1gyypqdj;
