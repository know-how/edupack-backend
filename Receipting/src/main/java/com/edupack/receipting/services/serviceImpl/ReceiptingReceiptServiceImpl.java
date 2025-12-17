package com.edupack.receipting.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.receipting.Models.ReceiptingReceipt;
import com.edupack.receipting.Repositories.ReceiptingReceiptRepository;
import com.edupack.receipting.services.ReceiptingReceiptService;
import com.edupack.receipting.services.commands.CreateReceipt;
import org.springframework.stereotype.Service;
import lombok.val;

@Service
public class ReceiptingReceiptServiceImpl extends DomainServiceImpl<ReceiptingReceipt, CreateReceipt, CreateReceipt>
        implements ReceiptingReceiptService {

    private final ReceiptingReceiptRepository receiptingReceiptRepository;

    public ReceiptingReceiptServiceImpl(ReceiptingReceiptRepository receiptingReceiptRepository) {
        super(receiptingReceiptRepository);
        this.receiptingReceiptRepository = receiptingReceiptRepository;
    }

    @Override
    public ReceiptingReceipt create(CreateReceipt createReceipt) {
        try {
            // Validation logic here if needed
            val receipt = ReceiptingReceipt.fromCommand(createReceipt);
            return receiptingReceiptRepository.save(receipt);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error creating receipt: " + ex.getMessage());
        }
    }

    @Override
    public ReceiptingReceipt update(CreateReceipt createReceipt) {
        try {
            val receipt = findById(createReceipt.getId());
            receipt.update(createReceipt);
            return receiptingReceiptRepository.save(receipt);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error updating receipt: " + ex.getMessage());
        }
    }

    @Override
    protected Class<ReceiptingReceipt> getEntityClass() {
        return null;
    }
}
