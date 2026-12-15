package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlanNotice;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoticeRepository extends BaseDao<PaymentPlanNotice> {

    List<PaymentPlanNotice> findByPlanIdOrderByNoticeNumberAsc(Long planId);

    Optional<PaymentPlanNotice> findByPlanIdAndNoticeNumber(Long planId, Integer noticeNumber);

    boolean existsByPlanIdAndNoticeNumber(Long planId, Integer noticeNumber);
}
