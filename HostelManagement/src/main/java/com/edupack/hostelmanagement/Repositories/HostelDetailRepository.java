package com.edupack.hostelmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelDetail;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Repositories
 * @Date 28/7/2023
 */
@Repository
public interface HostelDetailRepository extends BaseDao<HostelDetail> {
    /* Created by knowhow on 28/7/2023 */

    boolean existsByNameAndAddress(String name, String address);

    boolean existsByNameAndAddressAndIdIsNot(String name, String address, Long id);

    List<HostelDetail> findByDeletedFalseOrderByNameAsc();

    long countByDeletedFalse();
}
 