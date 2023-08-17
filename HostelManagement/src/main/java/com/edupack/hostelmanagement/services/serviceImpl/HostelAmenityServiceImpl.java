package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.HostelAmenity;
import com.edupack.hostelmanagement.Repositories.HostelAmenityRepository;
import com.edupack.hostelmanagement.services.HostelAmenityService;
import com.edupack.hostelmanagement.services.commands.CreateHostelAmenity;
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
public class HostelAmenityServiceImpl extends DomainServiceImpl<HostelAmenity, CreateHostelAmenity, CreateHostelAmenity>
implements HostelAmenityService{
    private final HostelAmenityRepository hostelAmenityRepository;

    public HostelAmenityServiceImpl(HostelAmenityRepository hostelAmenityRepository) {
        super(hostelAmenityRepository);
        this.hostelAmenityRepository = hostelAmenityRepository;
    }

    @Override
    public HostelAmenity create(CreateHostelAmenity createHostelAmenity) {
        try{
//            validate(createHostelAmenity);
            if(hostelAmenityRepository.existsByName(createHostelAmenity.getName())){
                throw new InvalidRequestException("Amenity already exists");
            }
            val amenity = HostelAmenity.fromCommand(createHostelAmenity);
            return hostelAmenityRepository.save(amenity);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HostelAmenity update(CreateHostelAmenity updateHostelAmenity) {
        try {
//            validate(updateDepartment);
            if(hostelAmenityRepository.existsByNameAndIdIsNot(updateHostelAmenity.getName(), updateHostelAmenity.getId())){
                throw new InvalidRequestException("Amenity already exists");
            }
            val amenity = findById(updateHostelAmenity.getId());
            amenity.update(updateHostelAmenity  );
            return hostelAmenityRepository.save(amenity);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HostelAmenity> getEntityClass() {
        return null;
    }

    /* Created by knowhow on 28/7/2023 */
}
 