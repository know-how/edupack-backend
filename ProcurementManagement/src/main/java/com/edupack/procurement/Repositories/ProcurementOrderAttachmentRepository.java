package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementOrderAttachment;

import java.util.List;

public interface ProcurementOrderAttachmentRepository extends BaseDao<ProcurementOrderAttachment> {

    List<ProcurementOrderAttachment> findByHeaderIdOrderByIdAsc(Long orderId);
}
