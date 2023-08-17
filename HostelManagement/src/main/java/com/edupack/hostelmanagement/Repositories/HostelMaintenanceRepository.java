package com.edupack.hostelmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelDetail;
import com.edupack.hostelmanagement.Models.HostelMaintenance;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Repositories
 * @Date 28/7/2023
 */
@Repository
public interface HostelMaintenanceRepository extends BaseDao<HostelMaintenance> {
    boolean existsByAndAssignedToAndAndHostel(String assignedTo, HostelDetail hostel);
}
