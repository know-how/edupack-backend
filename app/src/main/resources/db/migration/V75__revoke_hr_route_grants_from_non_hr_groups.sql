-- ============================================================================
-- V75: Remove HR-only onboarding/recruitment/profile grants that earlier demo
-- seeding gave to every group. Only ADMIN and HR_STAFF keep these routes;
-- user-group permissions remain the source of truth for the calendar.
-- ============================================================================
DELETE FROM public.user_group_route ugr
USING public.user_group g, public.route r
WHERE ugr.user_group_id = g.id
  AND ugr.route_id = r.id
  AND UPPER(g.name) NOT IN ('ADMIN', 'HR_STAFF')
  AND r.path IS NOT NULL
  AND (
      r.path = '/v1/hr/onboarding' OR r.path LIKE '/v1/hr/onboarding/%'
      OR r.path = '/v1/hr/recruitment/selection-schemes' OR r.path LIKE '/v1/hr/recruitment/selection-schemes/%'
      OR r.path = '/v1/hr/employee-profile' OR r.path LIKE '/v1/hr/employee-profile/%'
  );
