package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStage;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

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

    List<AdmissionStage> findAllByDeletedIsFalseOrderByPriorityAsc();

    Page<AdmissionStage> findByNameContainingIgnoreCaseAndDeletedIsFalse(String name, Pageable pageable);

//    Collection<AdmissionStage>
}
