package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.VoucherVirement;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherVirementRepository extends BaseDao<VoucherVirement> {

    List<VoucherVirement> findByDeletedFalseOrderByIdDesc();

    List<VoucherVirement> findByStatusIgnoreCaseAndDeletedFalseOrderByIdDesc(String status);

    long countByStatus(String status);
}
