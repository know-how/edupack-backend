package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventorySalesOrder;
import com.edupack.inventorymanagement.Repositories.InventorySalesOrderRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.InventorySalesOrderService;
import com.edupack.inventorymanagement.services.commands.CreateSalesOrder;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 10/10/2023
 */
@Service
public class InventorySalesOrderServiceImpl extends DomainServiceImpl<InventorySalesOrder, CreateSalesOrder,CreateSalesOrder> implements
        InventorySalesOrderService {

    private final InventorySalesOrderRepository inventorySalesOrderRepository;

    private final InventoryProductService inventoryProductService;

    public InventorySalesOrderServiceImpl(InventorySalesOrderRepository inventorySalesOrderRepository, InventoryProductService inventoryProductService) {
        super(inventorySalesOrderRepository);
        this.inventorySalesOrderRepository = inventorySalesOrderRepository;
        this.inventoryProductService = inventoryProductService;
    }

    @Override
    public InventorySalesOrder create(CreateSalesOrder createSalesOrder) {
        try{
            if (inventorySalesOrderRepository.existsBySalesOrderNumber(createSalesOrder.getSalesOrderNumber())){
                throw new InvalidRequestException("Record already exists");
            }
            val products =inventoryProductService.getProductsByIds(createSalesOrder.getOrderedItems());
            val salesOrder = InventorySalesOrder.fromCommand(createSalesOrder);
            salesOrder.setOrderedItems(products);
            return inventorySalesOrderRepository.save(salesOrder);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public InventorySalesOrder update(CreateSalesOrder createSalesOrder) {
        try{
            if(inventorySalesOrderRepository.existsBySalesOrderNumberAndIdIsNot(createSalesOrder.getSalesOrderNumber(), createSalesOrder.getId())){
                throw new InvalidRequestException("Record already exists");
            }
            val products = inventoryProductService.getProductsByIds(createSalesOrder.getOrderedItems());
            val salesOrder = findById(createSalesOrder.getId());
            salesOrder.setOrderedItems(products);
            salesOrder.update(createSalesOrder);
            return inventorySalesOrderRepository.save(salesOrder);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<InventorySalesOrder> getEntityClass() {
        return null;
    }
}
