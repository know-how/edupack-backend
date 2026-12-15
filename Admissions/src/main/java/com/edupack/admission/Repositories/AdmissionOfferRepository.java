package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionOffer;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionOfferRepository extends BaseDao<AdmissionOffer> {

    List<AdmissionOffer> findAllByDeletedIsFalseOrderByDateIssuedDesc();

    Optional<AdmissionOffer> findFirstByStudent_IdAndDeletedIsFalseOrderByIdDesc(Long studentId);

    long countByStudent_IdAndDeletedIsFalse(Long studentId);
}
