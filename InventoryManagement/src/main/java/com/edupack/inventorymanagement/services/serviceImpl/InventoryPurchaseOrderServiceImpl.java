package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventoryPurchaseOrder;
import com.edupack.inventorymanagement.Repositories.InventoryPurchaseOrderRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.InventoryPurchaseOrderService;
import com.edupack.inventorymanagement.services.commands.CreatePurchaseOrder;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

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
    private final InventoryProductService inventoryProductService;

    public InventoryPurchaseOrderServiceImpl(InventoryPurchaseOrderRepository inventoryPurchaseOrderRepository,
            InventoryProductService inventoryProductService) {
        super(inventoryPurchaseOrderRepository);
        this.inventoryPurchaseOrderRepository = inventoryPurchaseOrderRepository;
        this.inventoryProductService = inventoryProductService;
    }

    @Override
    public InventoryPurchaseOrder create(CreatePurchaseOrder createPurchaseOrder) {
        if (createPurchaseOrder == null) {
            throw new InvalidRequestException("Purchase order details are required");
        }
        try{
            if (inventoryPurchaseOrderRepository.existsByPurchaseOrderNumber(createPurchaseOrder.getPurchaseOrderNumber())){
                throw new InvalidRequestException("Record already exists");
            }
            val orderedItems = resolveOrderedItems(createPurchaseOrder.getOrderedItems());
            val purchaseOrder = InventoryPurchaseOrder.fromCommand(createPurchaseOrder);
            purchaseOrder.setOrderedItems(orderedItems);
            return inventoryPurchaseOrderRepository.save(purchaseOrder);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record: " + ex.getMessage());
        }
    }

    @Override
    public InventoryPurchaseOrder update(CreatePurchaseOrder createPurchaseOrder) {
        if (createPurchaseOrder == null || createPurchaseOrder.getId() == null) {
            throw new InvalidRequestException("Purchase order id is required");
        }
        try{
            if (inventoryPurchaseOrderRepository.existsByPurchaseOrderNumberAndIdIsNot(
                    createPurchaseOrder.getPurchaseOrderNumber(), createPurchaseOrder.getId())){
                throw new InvalidRequestException("Record already exists");
            }
            val orderedItems = resolveOrderedItems(createPurchaseOrder.getOrderedItems());
            val purchaseOrder = inventoryPurchaseOrderRepository.findById(createPurchaseOrder.getId())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Purchase order not found: " + createPurchaseOrder.getId()));
            purchaseOrder.update(createPurchaseOrder);
            purchaseOrder.setOrderedItems(orderedItems);
            return inventoryPurchaseOrderRepository.save(purchaseOrder);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    protected Class<InventoryPurchaseOrder> getEntityClass() {
        return InventoryPurchaseOrder.class;
    }

    private List<InventoryProduct> resolveOrderedItems(List<Long> orderedItemIds) {
        if (orderedItemIds == null || orderedItemIds.isEmpty()) {
            throw new InvalidRequestException("A purchase order must contain at least one item");
        }
        List<Long> distinctIds = orderedItemIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (distinctIds.isEmpty()) {
            throw new InvalidRequestException("A purchase order must contain at least one item");
        }
        List<InventoryProduct> products = inventoryProductService.getProductsByIds(distinctIds);
        if (products == null || products.size() != distinctIds.size()) {
            throw new RecordNotFoundException("One or more purchase order items could not be found");
        }
        return products;
    }
}
