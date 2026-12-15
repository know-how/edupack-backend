package com.edupack.hostelmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelHistory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HostelHistoryRepository extends BaseDao<HostelHistory> {

    List<HostelHistory> findByDeletedFalseOrderByCheckInDateDesc();

    List<HostelHistory> findByStudent_IdAndDeletedFalseOrderByCheckInDateDesc(Long studentId);

    long countByDeletedFalse();
}
