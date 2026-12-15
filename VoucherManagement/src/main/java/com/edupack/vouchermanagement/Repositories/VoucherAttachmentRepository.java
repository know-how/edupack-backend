package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.VoucherAttachment;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherAttachmentRepository extends BaseDao<VoucherAttachment> {

    List<VoucherAttachment> findByVoucherIdOrderByIdDesc(Long voucherId);

    long countByVoucherId(Long voucherId);
}
