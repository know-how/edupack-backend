package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStageHistory;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupac.Repositories
 * @Date 11/11/2022
 */

@Repository
public interface AdmissionStageHistoryRepository extends BaseDao<AdmissionStageHistory> {
    Optional<AdmissionStageHistory> findByStudent(AdmissionStudent student);
}
