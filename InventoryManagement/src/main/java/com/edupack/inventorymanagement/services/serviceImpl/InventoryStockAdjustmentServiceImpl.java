package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryStockAdjustment;
import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import com.edupack.inventorymanagement.Repositories.InventoryStockAdjustmentRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.InventoryStockAdjustmentService;
import com.edupack.inventorymanagement.services.InventoryTransactionsService;
import com.edupack.inventorymanagement.services.InventoryWarehouseService;
import com.edupack.inventorymanagement.services.commands.CreateStockAdjustment;
import com.edupack.inventorymanagement.services.commands.CreateStockTransaction;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 10/10/2023
 */
@Service
@Transactional
public class InventoryStockAdjustmentServiceImpl extends DomainServiceImpl<InventoryStockAdjustment, CreateStockAdjustment,CreateStockAdjustment> implements
        InventoryStockAdjustmentService {

    private final InventoryStockAdjustmentRepository inventoryStockAdjustmentRepository;
    private final InventoryWarehouseService inventoryWarehouseService;
    private final InventoryProductService inventoryProductService;
    private final InventoryTransactionsService inventoryTransactionalService;

    public InventoryStockAdjustmentServiceImpl(InventoryStockAdjustmentRepository inventoryStockAdjustmentRepository, InventoryWarehouseService inventoryWarehouseService, InventoryProductService inventoryProductService, InventoryTransactionsService inventoryTransactionalService) {
        super(inventoryStockAdjustmentRepository);
        this.inventoryStockAdjustmentRepository = inventoryStockAdjustmentRepository;
        this.inventoryWarehouseService = inventoryWarehouseService;
        this.inventoryProductService = inventoryProductService;
        this.inventoryTransactionalService = inventoryTransactionalService;
    }

    @Override
    public InventoryStockAdjustment create(CreateStockAdjustment createStockAdjustment) {
        try{
            val createTransaction = new CreateStockTransaction();
            val warehouse = inventoryWarehouseService.findById(createStockAdjustment.getWarehouse());
            val product = inventoryProductService.findById(createStockAdjustment.getProduct());
            val adjustment = InventoryStockAdjustment.fromCommand(createStockAdjustment);
            adjustment.setProduct(product);
            adjustment.setWarehouse(warehouse);

            createTransaction.setTransactionType(InventoryTransactionType.ADJUSTMENT);
            createTransaction.setProduct(createStockAdjustment.getProduct());
            createTransaction.setQuantity(createStockAdjustment.getQuantityAdjustment());
            createTransaction.setWarehouse(createStockAdjustment.getWarehouse());
            createTransaction.setCostPrice(product.getCostPrice());
            createTransaction.setTotalValue(product.getCostPrice().multiply(
                    java.math.BigDecimal.valueOf(createStockAdjustment.getQuantityAdjustment())));

            inventoryTransactionalService.create(createTransaction);
            return inventoryStockAdjustmentRepository.save(adjustment);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public InventoryStockAdjustment update(CreateStockAdjustment createStockAdjustment) {
        return null;
    }

    @Override
    protected Class<InventoryStockAdjustment> getEntityClass() {
        return null;
    }
}
