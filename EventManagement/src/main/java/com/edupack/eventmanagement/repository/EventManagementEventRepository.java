package com.edupack.eventmanagement.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.eventmanagement.model.EventManagementEvent;

import java.util.List;

public interface EventManagementEventRepository extends BaseDao<EventManagementEvent> {
    List<EventManagementEvent> findByDeletedFalseOrderByStartDateTimeAsc();
}
