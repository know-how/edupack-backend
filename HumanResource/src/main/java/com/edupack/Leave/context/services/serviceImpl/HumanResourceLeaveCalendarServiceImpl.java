package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveCalendar;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveCalendarRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepsoitory;
import com.edupack.Leave.context.services.HumanResourceLeaveCalendarService;
import com.edupack.Leave.context.services.commands.CreateLeaveCalendar;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 20/09/2023
 */
@Service
public class HumanResourceLeaveCalendarServiceImpl extends DomainServiceImpl<HumanResourceLeaveCalendar, CreateLeaveCalendar,CreateLeaveCalendar> implements
        HumanResourceLeaveCalendarService {

    private final HumanResourceLeaveCalendarRepository humanResourceLeaveCalendarRepository;
    private final HumanResourceLeaveTypeRepsoitory humanResourceLeaveTypeRepsoitory;

    public HumanResourceLeaveCalendarServiceImpl(HumanResourceLeaveCalendarRepository humanResourceLeaveCalendarRepository, HumanResourceLeaveTypeRepsoitory humanResourceLeaveTypeRepsoitory) {
        super(humanResourceLeaveCalendarRepository);
        this.humanResourceLeaveCalendarRepository = humanResourceLeaveCalendarRepository;
        this.humanResourceLeaveTypeRepsoitory = humanResourceLeaveTypeRepsoitory;
    }

    @Override
    public HumanResourceLeaveCalendar create(CreateLeaveCalendar createLeaveCalendar) {
        try{
            val leaveCalender = HumanResourceLeaveCalendar.fromCommand(createLeaveCalendar);
            val leaveType = humanResourceLeaveTypeRepsoitory.findById(createLeaveCalendar.getLeaveType())
                    .orElseThrow(() -> new IllegalArgumentException("Leave type not found"));
            leaveCalender.setLeaveType(leaveType);
            return humanResourceLeaveCalendarRepository.save(leaveCalender);
        }catch (RuntimeException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveCalendar update(CreateLeaveCalendar createLeaveCalendar) {
        try{
            val leaveCalender = findById(createLeaveCalendar.getId());
            leaveCalender.update(createLeaveCalendar);
            val leaveType = humanResourceLeaveTypeRepsoitory.findById(createLeaveCalendar.getLeaveType())
                    .orElseThrow(() -> new IllegalArgumentException("Leave type not found"));
            leaveCalender.setLeaveType(leaveType);
            return humanResourceLeaveCalendarRepository.save(leaveCalender);
        }catch (RuntimeException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<HumanResourceLeaveCalendar> getEntityClass() {
        return null;
    }
}
