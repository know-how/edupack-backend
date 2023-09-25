package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStage;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 9/11/2022
 */
@Repository
public interface AdmissionStageRepository extends BaseDao<AdmissionStage> {

    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);

//    Collection<AdmissionStage>
}
