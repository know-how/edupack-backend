-- Unify on module-governed permissions.
-- Removes the legacy hardcoded authorities (previously seeded from the
-- Authorities enum). Permissions now come from the live API surface via the
-- module permission sync (SystemModule -> Route -> Authority) and are grouped
-- into Group Matrix / roles from there. ROLE_ADMIN is intentionally kept.
DELETE FROM role_authorities
WHERE authority_id IN (
    SELECT id FROM authority WHERE name IN (
        'CREATE_USER', 'UPDATE_USER', 'DISABLE_USER', 'LOCK_USER',
        'CREATE_GROUP_AUTHORITY', 'DELETE_GROUP_AUTHORITY',
        'CREATE_GROUP_USER',
        'CREATE_USER_AUTHORITY', 'DELETE_USER_AUTHORITY',
        'CREATE_GROUP', 'UPDATE_GROUP'
    )
);

DELETE FROM group_authority
WHERE authority_id IN (
    SELECT id FROM authority WHERE name IN (
        'CREATE_USER', 'UPDATE_USER', 'DISABLE_USER', 'LOCK_USER',
        'CREATE_GROUP_AUTHORITY', 'DELETE_GROUP_AUTHORITY',
        'CREATE_GROUP_USER',
        'CREATE_USER_AUTHORITY', 'DELETE_USER_AUTHORITY',
        'CREATE_GROUP', 'UPDATE_GROUP'
    )
);

DELETE FROM user_authority
WHERE authority_id IN (
    SELECT id FROM authority WHERE name IN (
        'CREATE_USER', 'UPDATE_USER', 'DISABLE_USER', 'LOCK_USER',
        'CREATE_GROUP_AUTHORITY', 'DELETE_GROUP_AUTHORITY',
        'CREATE_GROUP_USER',
        'CREATE_USER_AUTHORITY', 'DELETE_USER_AUTHORITY',
        'CREATE_GROUP', 'UPDATE_GROUP'
    )
);

DELETE FROM authority_route
WHERE authority_id IN (
    SELECT id FROM authority WHERE name IN (
        'CREATE_USER', 'UPDATE_USER', 'DISABLE_USER', 'LOCK_USER',
        'CREATE_GROUP_AUTHORITY', 'DELETE_GROUP_AUTHORITY',
        'CREATE_GROUP_USER',
        'CREATE_USER_AUTHORITY', 'DELETE_USER_AUTHORITY',
        'CREATE_GROUP', 'UPDATE_GROUP'
    )
);

DELETE FROM authority
WHERE name IN (
    'CREATE_USER', 'UPDATE_USER', 'DISABLE_USER', 'LOCK_USER',
    'CREATE_GROUP_AUTHORITY', 'DELETE_GROUP_AUTHORITY',
    'CREATE_GROUP_USER',
    'CREATE_USER_AUTHORITY', 'DELETE_USER_AUTHORITY',
    'CREATE_GROUP', 'UPDATE_GROUP'
);
