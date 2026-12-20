package com.edupack.eventmanagement.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.eventmanagement.model.EventManagementRegistration;

import java.util.List;

public interface EventManagementRegistrationRepository extends BaseDao<EventManagementRegistration> {
    List<EventManagementRegistration> findByDeletedFalseOrderByIdDesc();
    List<EventManagementRegistration> findByEventIdAndDeletedFalseOrderByIdDesc(Long eventId);
    long countByEventIdAndDeletedFalse(Long eventId);
    long countByEventIdAndStatusAndDeletedFalse(Long eventId, String status);
}
