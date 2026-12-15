package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.HostelRoomCategory;
import com.edupack.hostelmanagement.Repositories.HostelRoomCategoryRepository;
import com.edupack.hostelmanagement.services.HostelRoomCategoryService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRoomCategory;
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
public class HostelRoomCategoryServiceImpl extends DomainServiceImpl<HostelRoomCategory, CreateHostelRoomCategory,CreateHostelRoomCategory> implements
        HostelRoomCategoryService {
    /* Created by knowhow on 28/7/2023 */

    private final HostelRoomCategoryRepository hostelRoomCategoryRepository;

    public HostelRoomCategoryServiceImpl(HostelRoomCategoryRepository hostelRoomCategoryRepository) {
        super(hostelRoomCategoryRepository);
        this.hostelRoomCategoryRepository = hostelRoomCategoryRepository;
    }

    @Override
    public HostelRoomCategory create(CreateHostelRoomCategory createHostelRoomCategory) {
        try{
//            validate(createHostelAmenity);
            if(hostelRoomCategoryRepository.existsByCategory(createHostelRoomCategory.getCategory())){
                throw new InvalidRequestException("Hostel category already sent");
            }
            val category = HostelRoomCategory.fromCommand(createHostelRoomCategory);
            return hostelRoomCategoryRepository.save(category);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HostelRoomCategory update(CreateHostelRoomCategory updateHostelRoomCategory) {
        try {
//            validate(updateDepartment);

            if(hostelRoomCategoryRepository.existsByCategoryAndIdIsNot(updateHostelRoomCategory.getCategory(), updateHostelRoomCategory.getId())){
                throw new InvalidRequestException("Hostel category already exists");
            }
            val category = findById(updateHostelRoomCategory.getId());
            category.update(updateHostelRoomCategory );
            return hostelRoomCategoryRepository.save(category);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HostelRoomCategory> getEntityClass() {
        return HostelRoomCategory.class;
    }
}
 