package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventoryStockAdjustment;
import com.edupack.inventorymanagement.Models.InventoryWarehouse;
import com.edupack.inventorymanagement.Models.enums.AdjumentType;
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

import java.math.BigDecimal;
import java.util.NoSuchElementException;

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
        validate(createStockAdjustment);
        try{
            val warehouse = requireWarehouse(createStockAdjustment.getWarehouse());
            val product = requireProduct(createStockAdjustment.getProduct());
            boolean outflow = isOutflow(createStockAdjustment.getAdjustmentType());
            int quantity = createStockAdjustment.getQuantityAdjustment();

            if (outflow) {
                int onHand = inventoryTransactionalService.getOnHandQuantity(product.getId(), warehouse.getId());
                if (quantity > onHand) {
                    throw new InvalidRequestException(
                            "Adjustment quantity exceeds stock on hand for the selected warehouse");
                }
            }

            val adjustment = InventoryStockAdjustment.fromCommand(createStockAdjustment);
            adjustment.setProduct(product);
            adjustment.setWarehouse(warehouse);

            val createTransaction = new CreateStockTransaction();
            createTransaction.setTransactionType(InventoryTransactionType.ADJUSTMENT);
            createTransaction.setProduct(product.getId());
            createTransaction.setQuantity(outflow ? -quantity : quantity);
            createTransaction.setWarehouse(warehouse.getId());
            BigDecimal costPrice = product.getCostPrice() != null ? product.getCostPrice() : BigDecimal.ZERO;
            createTransaction.setCostPrice(costPrice);
            createTransaction.setTotalValue(costPrice.multiply(BigDecimal.valueOf(quantity)));

            inventoryTransactionalService.createAdjustmentTransaction(createTransaction);
            return inventoryStockAdjustmentRepository.save(adjustment);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record: " + ex.getMessage());
        }
    }

    @Override
    public InventoryStockAdjustment update(CreateStockAdjustment createStockAdjustment) {
        if (createStockAdjustment == null || createStockAdjustment.getId() == null) {
            throw new InvalidRequestException("Stock adjustment id is required");
        }
        validate(createStockAdjustment);
        try{
            val adjustment = inventoryStockAdjustmentRepository.findById(createStockAdjustment.getId())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Stock adjustment not found: " + createStockAdjustment.getId()));
            val warehouse = requireWarehouse(createStockAdjustment.getWarehouse());
            val product = requireProduct(createStockAdjustment.getProduct());
            int quantity = createStockAdjustment.getQuantityAdjustment();

            if (isOutflow(createStockAdjustment.getAdjustmentType())) {
                int onHand = inventoryTransactionalService.getOnHandQuantity(product.getId(), warehouse.getId());
                onHand = addBackExistingOutflow(adjustment, product.getId(), warehouse.getId(), onHand);
                if (quantity > onHand) {
                    throw new InvalidRequestException(
                            "Adjustment quantity exceeds stock on hand for the selected warehouse");
                }
            }

            adjustment.update(createStockAdjustment);
            adjustment.setProduct(product);
            adjustment.setWarehouse(warehouse);
            return inventoryStockAdjustmentRepository.save(adjustment);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    protected Class<InventoryStockAdjustment> getEntityClass() {
        return InventoryStockAdjustment.class;
    }

    private void validate(CreateStockAdjustment createStockAdjustment) {
        if (createStockAdjustment == null) {
            throw new InvalidRequestException("Stock adjustment details are required");
        }
        if (createStockAdjustment.getAdjustmentType() == null) {
            throw new InvalidRequestException("Adjustment type is required");
        }
        if (createStockAdjustment.getWarehouse() == null) {
            throw new InvalidRequestException("Warehouse is required");
        }
        if (createStockAdjustment.getProduct() == null) {
            throw new InvalidRequestException("Product is required");
        }
        if (createStockAdjustment.getQuantityAdjustment() == null
                || createStockAdjustment.getQuantityAdjustment() <= 0) {
            throw new InvalidRequestException("Adjustment quantity must be greater than zero");
        }
    }

    private boolean isOutflow(AdjumentType adjustmentType) {
        return adjustmentType == AdjumentType.DECREASE
                || adjustmentType == AdjumentType.NEGATIVE
                || adjustmentType == AdjumentType.WRITE_OFF;
    }

    private int addBackExistingOutflow(InventoryStockAdjustment existing, Long productId, Long warehouseId, int onHand) {
        if (existing == null || !isOutflow(existing.getAdjustmentType())
                || existing.getProduct() == null || existing.getWarehouse() == null
                || existing.getQuantityAdjustment() == null) {
            return onHand;
        }
        if (productId.equals(existing.getProduct().getId()) && warehouseId.equals(existing.getWarehouse().getId())) {
            return onHand + existing.getQuantityAdjustment();
        }
        return onHand;
    }

    private InventoryWarehouse requireWarehouse(Long warehouseId) {
        try{
            return inventoryWarehouseService.findById(warehouseId);
        }catch (NoSuchElementException ex){
            throw new RecordNotFoundException("Warehouse not found: " + warehouseId);
        }
    }

    private InventoryProduct requireProduct(Long productId) {
        try{
            return inventoryProductService.findById(productId);
        }catch (NoSuchElementException ex){
            throw new RecordNotFoundException("Product not found: " + productId);
        }
    }
}
