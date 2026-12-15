package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.HostelMaintenance;
import com.edupack.hostelmanagement.Repositories.HostelMaintenanceRepository;
import com.edupack.hostelmanagement.services.HostelDetailsService;
import com.edupack.hostelmanagement.services.HostelMaintenanceService;
import com.edupack.hostelmanagement.services.commands.CreateHostelMaintenance;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services.serviceImpl
 * @Date 28/7/2023
 */
@Slf4j
@Service
public class HostelMaintenanceServiceImpl extends DomainServiceImpl<HostelMaintenance, CreateHostelMaintenance,CreateHostelMaintenance> implements
        HostelMaintenanceService {
    /* Created by knowhow on 28/7/2023 */

    private final HostelMaintenanceRepository hostelMaintenanceRepository;
    private final HostelDetailsService hostelDetailsService;

    public HostelMaintenanceServiceImpl(HostelMaintenanceRepository hostelMaintenanceRepository, HostelDetailsService hostelDetailsService) {
        super(hostelMaintenanceRepository);
        this.hostelMaintenanceRepository = hostelMaintenanceRepository;
        this.hostelDetailsService = hostelDetailsService;
    }

    @Override
    public HostelMaintenance create(CreateHostelMaintenance createHostelMaintenance) {
        try{
//            validate(createHostelAmenity);
            if(hostelMaintenanceRepository.existsByAndAssignedToAndAndHostel(createHostelMaintenance.getAssignedTo(), createHostelMaintenance.getHostel())){
                throw new InvalidRequestException("Maintanance already exists");
            }
            val maintenance = HostelMaintenance.fromCommand(createHostelMaintenance);
            return hostelMaintenanceRepository.save(maintenance);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HostelMaintenance update(CreateHostelMaintenance createHostelMaintenance) {
        return null;
    }

    @Override
    protected Class<HostelMaintenance> getEntityClass() {
        return null;
    }
}
 