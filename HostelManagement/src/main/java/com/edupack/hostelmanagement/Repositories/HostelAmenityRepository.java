package com.edupack.hostelmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelAmenity;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Repositories
 * @Date 28/7/2023
 */
@Repository
public interface HostelAmenityRepository extends BaseDao<HostelAmenity> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
