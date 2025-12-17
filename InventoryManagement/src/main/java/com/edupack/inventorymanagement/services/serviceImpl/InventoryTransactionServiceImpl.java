package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryTransaction;
import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import com.edupack.inventorymanagement.Repositories.InventoryTransactionsRepository;
import com.edupack.inventorymanagement.services.*;
import com.edupack.inventorymanagement.services.commands.CreateStockTransaction;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 10/10/2023
 */
@Service
public class InventoryTransactionServiceImpl
        extends DomainServiceImpl<InventoryTransaction, CreateStockTransaction, CreateStockTransaction> implements
        InventoryTransactionsService {

    private final InventoryTransactionsRepository inventoryTransactionsRepository;
    private final InventoryProductService inventoryProductService;
    private final InventoryWarehouseService inventoryWarehouseService;
    private final InventoryCustomerService inventoryCustomerService;
    private final InventoryPurchaseOrderService inventoryPurchaseOrderService;
    private final InventorySalesOrderService inventorySalesOrderService;

    public InventoryTransactionServiceImpl(InventoryTransactionsRepository inventoryTransactionsRepository,
            InventoryProductService inventoryProductService, InventoryWarehouseService inventoryWarehouseService,
            InventoryCustomerService inventoryCustomerService,
            InventoryPurchaseOrderService inventoryPurchaseOrderService,
            InventorySalesOrderService inventorySalesOrderService) {
        super(inventoryTransactionsRepository);
        this.inventoryTransactionsRepository = inventoryTransactionsRepository;
        this.inventoryProductService = inventoryProductService;
        this.inventoryWarehouseService = inventoryWarehouseService;
        this.inventoryCustomerService = inventoryCustomerService;
        this.inventoryPurchaseOrderService = inventoryPurchaseOrderService;
        this.inventorySalesOrderService = inventorySalesOrderService;
    }

    @Override
    public InventoryTransaction create(CreateStockTransaction createStockTransaction) {
        try {
            val product = inventoryProductService.findById(createStockTransaction.getProduct());
            val warehouse = inventoryWarehouseService.findById(createStockTransaction.getWarehouse());
            val destWarehouse = inventoryWarehouseService.findById(createStockTransaction.getDestWarehouse());
            val purchaseOrder = inventoryPurchaseOrderService
                    .findById(createStockTransaction.getPurchaseOrderReference());
            val salesOrder = inventorySalesOrderService.findById(createStockTransaction.getSalesOrderReference());
            val transaction = InventoryTransaction.fromCommand(createStockTransaction);
            if (createStockTransaction.getTransactionType().equals(InventoryTransactionType.TRANSFER)) {
                transaction.setDestWarehouse(destWarehouse);
                transaction.setProduct(product);
            }
            if (salesOrder != null) {
                transaction.setSalesOrderReference(salesOrder);
            }
            if (purchaseOrder != null) {
                transaction.setPurchaseOrderReference(purchaseOrder);
            }
            transaction.setWarehouse(warehouse);
            return inventoryTransactionsRepository.save(transaction);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error creating record " + ex);
        }
    }

    @Override
    public InventoryTransaction update(CreateStockTransaction createStockTransaction) {
        return null;
    }

    @Override
    protected Class<InventoryTransaction> getEntityClass() {
        return null;
    }

    @Override
    public org.springframework.data.domain.Page<InventoryTransaction> findByProductId(Long productId,
            org.springframework.data.domain.Pageable pageable) {
        return inventoryTransactionsRepository.findByProduct_Id(productId, pageable);
    }
}
