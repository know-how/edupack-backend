package com.edupack.hostelmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelDetail;
import com.edupack.hostelmanagement.Models.HostelRoom;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HostelRoomRepository extends BaseDao<HostelRoom> {

    boolean existsByRoomNumberAndHostel(String roomNumber, HostelDetail hostel);

    boolean existsByRoomNumberAndHostelAndIdIsNot(String roomNumber, HostelDetail hostel, Long id);

    List<HostelRoom> findByHostel_IdAndDeletedFalseOrderByRoomNumberAsc(Long hostelId);

    List<HostelRoom> findByDeletedFalseOrderByRoomNumberAsc();

    long countByDeletedFalse();

    long countByDeletedFalseAndAvailabilityTrue();

    long countByDeletedFalseAndAvailabilityFalse();

    long countByHostel_IdAndDeletedFalse(Long hostelId);

    long countByHostel_IdAndDeletedFalseAndAvailabilityFalse(Long hostelId);
}
