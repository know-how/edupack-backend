package com.edupack.admission.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.admission.Models.AdmissionStageApprover;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupac.Repositories
 * @Date 10/11/2022
 */
@Repository
public interface AdmissionStageApproverRepository extends BaseDao<AdmissionStageApprover> {

    boolean existsByIdAndEmployee(Long id, HumanResourceEmployee employee);
}
