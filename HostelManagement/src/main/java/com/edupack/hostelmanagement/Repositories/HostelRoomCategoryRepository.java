package com.edupack.hostelmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelRoomCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HostelRoomCategoryRepository extends BaseDao<HostelRoomCategory> {

    boolean existsByCategory(String category);

    boolean existsByCategoryAndIdIsNot(String category, Long id);

    List<HostelRoomCategory> findByDeletedFalseOrderByCategoryAsc();

    Page<HostelRoomCategory> findByDeletedFalseAndCategoryContainingIgnoreCase(String search, Pageable pageable);
}
