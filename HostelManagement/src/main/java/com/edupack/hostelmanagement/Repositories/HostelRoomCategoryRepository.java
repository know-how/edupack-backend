package com.edupack.hostelmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelRoomCategory;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Repositories
 * @Date 28/7/2023
 */
@Repository
public interface HostelRoomCategoryRepository extends BaseDao<HostelRoomCategory> {
    boolean existsByCategory(String category);
    boolean existsByCategoryAndIdIsNot(String category, Long id);
}
