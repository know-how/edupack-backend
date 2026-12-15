package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.HostelRoom;
import com.edupack.hostelmanagement.Repositories.HostelRoomRepository;
import com.edupack.hostelmanagement.services.HostelDetailsService;
import com.edupack.hostelmanagement.services.HostelRoomCategoryService;
import com.edupack.hostelmanagement.services.HostelRoomService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRoom;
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
public class HostelRoomServiceImpl extends DomainServiceImpl<HostelRoom, CreateHostelRoom,CreateHostelRoom> implements
        HostelRoomService {
    /* Created by knowhow on 28/7/2023 */

    private final HostelRoomRepository hostelRoomRepository;
    private final HostelDetailsService hostelDetailsService;
    private final HostelRoomCategoryService hostelRoomCategoryService;

    public HostelRoomServiceImpl(HostelRoomRepository hostelRoomRepository, HostelDetailsService hostelDetailsService, HostelRoomCategoryService hostelRoomCategoryService) {
        super(hostelRoomRepository);
        this.hostelRoomRepository = hostelRoomRepository;
        this.hostelDetailsService = hostelDetailsService;
        this.hostelRoomCategoryService = hostelRoomCategoryService;
    }

    @Override
    public HostelRoom create(CreateHostelRoom createHostelRoom) {
        try{
//            validate(createHostelAmenity);
            val hostel = hostelDetailsService.findById(createHostelRoom.getHostel());
            val category = hostelRoomCategoryService.findById(createHostelRoom.getCategory());
            if(hostelRoomRepository.existsByRoomNumberAndHostel(createHostelRoom.getRoomNumber(),hostel)){
                throw new InvalidRequestException("Hostel room already exist");
            }
            val room = HostelRoom.fromCommand(createHostelRoom);
            room.setHostel(hostel);
            room.setCategory(category);
            return hostelRoomRepository.save(room);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HostelRoom update(CreateHostelRoom updateHostelRoom) {
        try {
//            validate(updateDepartment);

            val hostel = hostelDetailsService.findById(updateHostelRoom.getHostel());
            val category = hostelRoomCategoryService.findById(updateHostelRoom.getCategory());
            if(hostelRoomRepository.existsByRoomNumberAndHostelAndIdIsNot(updateHostelRoom.getRoomNumber(),hostel, updateHostelRoom.getId())){
                throw new InvalidRequestException("Hostel room already exists");
            }
            val room = findById(updateHostelRoom.getId());
            room.update(updateHostelRoom);
            room.setHostel(hostel);
            room.setCategory(category);
            return hostelRoomRepository.save(room);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HostelRoom> getEntityClass() {
        return HostelRoom.class;
    }
}
 