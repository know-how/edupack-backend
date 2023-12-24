package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveCalendar;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveCalendarRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveCalendarService;
import com.edupack.Leave.context.services.commands.CreateLeaveCalendar;
import com.edupack.commons.service.DomainServiceImpl;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 20/09/2023
 */
public class HumanResourceLeaveCalendarServiceImpl extends DomainServiceImpl<HumanResourceLeaveCalendar, CreateLeaveCalendar,CreateLeaveCalendar> implements
        HumanResourceLeaveCalendarService {

    private final HumanResourceLeaveCalendarRepository humanResourceLeaveCalendarRepository;

    public HumanResourceLeaveCalendarServiceImpl(HumanResourceLeaveCalendarRepository humanResourceLeaveCalendarRepository) {
        super(humanResourceLeaveCalendarRepository);
        this.humanResourceLeaveCalendarRepository = humanResourceLeaveCalendarRepository;
    }

    @Override
    public HumanResourceLeaveCalendar create(CreateLeaveCalendar createLeaveCalendar) {
        return null;
    }

    @Override
    public HumanResourceLeaveCalendar update(CreateLeaveCalendar createLeaveCalendar) {
        return null;
    }

    @Override
    protected Class<HumanResourceLeaveCalendar> getEntityClass() {
        return null;
    }
}
