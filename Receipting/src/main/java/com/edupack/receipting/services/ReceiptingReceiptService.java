package com.edupack.receipting.services;

import com.edupack.receipting.Models.ReceiptingReceipt;
import com.edupack.receipting.services.commands.CreateReceipt;
import com.edupack.commons.service.DomainService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReceiptingReceiptService extends DomainService<ReceiptingReceipt, CreateReceipt, CreateReceipt> {
    // Add specific methods created in controller audit
    // none specific yet besides basic CRUD which DomainService provides usually
}
