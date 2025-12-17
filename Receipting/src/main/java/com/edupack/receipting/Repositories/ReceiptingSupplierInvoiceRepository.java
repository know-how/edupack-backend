package com.edupack.receipting.Repositories;

import com.edupack.receipting.Models.ReceiptingSupplierInvoice;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * Repository for ReceiptingSupplierInvoice
 */
@Repository
public interface ReceiptingSupplierInvoiceRepository extends BaseDao<ReceiptingSupplierInvoice> {
    // Add custom queries if needed by controller, e.g. unpaids
}
