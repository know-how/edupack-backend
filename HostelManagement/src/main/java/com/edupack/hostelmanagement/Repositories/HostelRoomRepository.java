package com.edupack.hostelmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelDetail;
import com.edupack.hostelmanagement.Models.HostelRoom;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Repositories
 * @Date 28/7/2023
 */
@Repository
public interface HostelRoomRepository extends BaseDao<HostelRoom> {
    boolean existsByRoom_numberAndHostel(String room_number, HostelDetail hostel);
    boolean existsByRoom_numberAndHostelAndIdIsNot(String room_number, HostelDetail hostel, Long id);
}
