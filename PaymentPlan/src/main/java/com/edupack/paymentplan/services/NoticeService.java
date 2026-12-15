package com.edupack.paymentplan.services;

import com.edupack.paymentplan.Model.PaymentPlan;
import com.edupack.paymentplan.Model.PaymentPlanNotice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NoticeService {

    Page<PaymentPlan> defaulters(Pageable pageable);

    List<PaymentPlanNotice> createNotices(int level);
}
