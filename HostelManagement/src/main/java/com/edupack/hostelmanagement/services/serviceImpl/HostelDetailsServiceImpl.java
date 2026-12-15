package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.HostelDetail;
import com.edupack.hostelmanagement.Repositories.HostelDetailRepository;
import com.edupack.hostelmanagement.services.HostelDetailsService;
import com.edupack.hostelmanagement.services.commands.CreateHostel;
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
public class HostelDetailsServiceImpl extends DomainServiceImpl<HostelDetail, CreateHostel,CreateHostel> implements
        HostelDetailsService {

    private final HostelDetailRepository hostelDetailRepository;

    public HostelDetailsServiceImpl(HostelDetailRepository hostelDetailRepository) {
        super(hostelDetailRepository);
        this.hostelDetailRepository = hostelDetailRepository;
    }

    @Override
    public HostelDetail create(CreateHostel createHostel) {
        try{
//            validate(createHostelAmenity);
            if(hostelDetailRepository.existsByNameAndAddress(createHostel.getName(), createHostel.getAddress())){
                throw new InvalidRequestException("Hostel already exists");
            }
            val hostel = HostelDetail.fromCommand(createHostel);
            return hostelDetailRepository.save(hostel);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HostelDetail update(CreateHostel updateHostel) {
        try {
//            validate(updateDepartment);
            if(hostelDetailRepository.existsByNameAndAddressAndIdIsNot(updateHostel.getName(),updateHostel.getAddress(), updateHostel.getId())){
                throw new InvalidRequestException("Hostel already exists");
            }
            val hostel = findById(updateHostel.getId());
            hostel.update(updateHostel );
            return hostelDetailRepository.save(hostel);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HostelDetail> getEntityClass() {
        return HostelDetail.class;
    }
    /* Created by knowhow on 28/7/2023 */
}
 