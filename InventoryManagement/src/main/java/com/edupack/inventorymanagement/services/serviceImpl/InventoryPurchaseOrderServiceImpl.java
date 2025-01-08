package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryPurchaseOrder;
import com.edupack.inventorymanagement.Repositories.InventoryPurchaseOrderRepository;
import com.edupack.inventorymanagement.services.InventoryPurchaseOrderService;
import com.edupack.inventorymanagement.services.commands.CreatePurchaseOrder;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 10/10/2023
 */
@Service
public class InventoryPurchaseOrderServiceImpl extends DomainServiceImpl<InventoryPurchaseOrder, CreatePurchaseOrder,CreatePurchaseOrder> implements
        InventoryPurchaseOrderService {

    private final InventoryPurchaseOrderRepository inventoryPurchaseOrderRepository;

    public InventoryPurchaseOrderServiceImpl(InventoryPurchaseOrderRepository inventoryPurchaseOrderRepository) {
        super(inventoryPurchaseOrderRepository);
        this.inventoryPurchaseOrderRepository = inventoryPurchaseOrderRepository;
    }

    @Override
    public InventoryPurchaseOrder create(CreatePurchaseOrder createPurchaseOrder) {
        try{
            if (inventoryPurchaseOrderRepository.existsByPurchaseOrderNumber(createPurchaseOrder.getPurchaseOrderNumber())){
                throw new InvalidRequestException("Record already exists");
            }
            val purchaseOrder = InventoryPurchaseOrder.fromCommand(createPurchaseOrder);
            return inventoryPurchaseOrderRepository.save(purchaseOrder);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public InventoryPurchaseOrder update(CreatePurchaseOrder createPurchaseOrder) {
        try{
            if (inventoryPurchaseOrderRepository.existsByPurchaseOrderNumberAndIdIsNot(createPurchaseOrder.getPurchaseOrderNumber(), createPurchaseOrder.getId())){
                throw new InvalidRequestException("Record already exists");
            }
            val purchaseOrder = findById(createPurchaseOrder.getId());
            purchaseOrder.update(createPurchaseOrder);
            return inventoryPurchaseOrderRepository.save(purchaseOrder);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<InventoryPurchaseOrder> getEntityClass() {
        return null;
    }
}
