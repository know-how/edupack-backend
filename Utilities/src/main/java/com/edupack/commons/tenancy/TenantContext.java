package com.edupack.commons.tenancy;

public final class TenantContext {

    public static final Long DEFAULT_INSTITUTE_ID = 1L;
    private static final ThreadLocal<Long> CURRENT = new ThreadLocal<>();

    private TenantContext() {}

    public static Long getInstituteId() {
        Long id = CURRENT.get();
        return id == null ? DEFAULT_INSTITUTE_ID : id;
    }

    public static void setInstituteId(Long instituteId) {
        if (instituteId == null || instituteId <= 0) {
            CURRENT.remove();
        } else {
            CURRENT.set(instituteId);
        }
    }

    public static void clear() {
        CURRENT.remove();
    }
}
