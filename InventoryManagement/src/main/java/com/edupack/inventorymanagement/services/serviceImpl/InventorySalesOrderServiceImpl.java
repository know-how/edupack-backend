package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryCustomer;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventorySalesOrder;
import com.edupack.inventorymanagement.Repositories.InventoryCustomerRepository;
import com.edupack.inventorymanagement.Repositories.InventorySalesOrderRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.InventorySalesOrderService;
import com.edupack.inventorymanagement.services.commands.CreateSalesOrder;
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
public class InventorySalesOrderServiceImpl extends DomainServiceImpl<InventorySalesOrder, CreateSalesOrder,CreateSalesOrder> implements
        InventorySalesOrderService {

    private final InventorySalesOrderRepository inventorySalesOrderRepository;
    private final InventoryProductService inventoryProductService;
    private final InventoryCustomerRepository inventoryCustomerRepository;

    public InventorySalesOrderServiceImpl(InventorySalesOrderRepository inventorySalesOrderRepository,
            InventoryProductService inventoryProductService,
            InventoryCustomerRepository inventoryCustomerRepository) {
        super(inventorySalesOrderRepository);
        this.inventorySalesOrderRepository = inventorySalesOrderRepository;
        this.inventoryProductService = inventoryProductService;
        this.inventoryCustomerRepository = inventoryCustomerRepository;
    }

    @Override
    public InventorySalesOrder create(CreateSalesOrder createSalesOrder) {
        if (createSalesOrder == null) {
            throw new InvalidRequestException("Sales order details are required");
        }
        try{
            if (inventorySalesOrderRepository.existsBySalesOrderNumber(createSalesOrder.getSalesOrderNumber())){
                throw new InvalidRequestException("Record already exists");
            }
            val customer = resolveCustomer(createSalesOrder.getCustomer());
            val products = resolveOrderedItems(createSalesOrder.getOrderedItems());
            val salesOrder = InventorySalesOrder.fromCommand(createSalesOrder);
            salesOrder.setCustomer(customer);
            salesOrder.setOrderedItems(products);
            return inventorySalesOrderRepository.save(salesOrder);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record: " + ex.getMessage());
        }
    }

    @Override
    public InventorySalesOrder update(CreateSalesOrder createSalesOrder) {
        if (createSalesOrder == null || createSalesOrder.getId() == null) {
            throw new InvalidRequestException("Sales order id is required");
        }
        try{
            if(inventorySalesOrderRepository.existsBySalesOrderNumberAndIdIsNot(
                    createSalesOrder.getSalesOrderNumber(), createSalesOrder.getId())){
                throw new InvalidRequestException("Record already exists");
            }
            val customer = resolveCustomer(createSalesOrder.getCustomer());
            val products = resolveOrderedItems(createSalesOrder.getOrderedItems());
            val salesOrder = inventorySalesOrderRepository.findById(createSalesOrder.getId())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Sales order not found: " + createSalesOrder.getId()));
            salesOrder.update(createSalesOrder);
            salesOrder.setCustomer(customer);
            salesOrder.setOrderedItems(products);
            return inventorySalesOrderRepository.save(salesOrder);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    protected Class<InventorySalesOrder> getEntityClass() {
        return InventorySalesOrder.class;
    }

    private InventoryCustomer resolveCustomer(Long customerId) {
        if (customerId == null) {
            throw new InvalidRequestException("Customer is required");
        }
        return inventoryCustomerRepository.findById(customerId)
                .orElseThrow(() -> new RecordNotFoundException("Customer not found: " + customerId));
    }

    private List<InventoryProduct> resolveOrderedItems(List<Long> orderedItemIds) {
        if (orderedItemIds == null || orderedItemIds.isEmpty()) {
            throw new InvalidRequestException("A sales order must contain at least one item");
        }
        List<Long> distinctIds = orderedItemIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (distinctIds.isEmpty()) {
            throw new InvalidRequestException("A sales order must contain at least one item");
        }
        List<InventoryProduct> products = inventoryProductService.getProductsByIds(distinctIds);
        if (products == null || products.size() != distinctIds.size()) {
            throw new RecordNotFoundException("One or more sales order items could not be found");
        }
        return products;
    }
}
