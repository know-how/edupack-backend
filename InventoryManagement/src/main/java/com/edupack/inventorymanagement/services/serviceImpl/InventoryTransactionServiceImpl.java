package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventoryPurchaseOrder;
import com.edupack.inventorymanagement.Models.InventorySalesOrder;
import com.edupack.inventorymanagement.Models.InventoryTransaction;
import com.edupack.inventorymanagement.Models.InventoryWarehouse;
import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import com.edupack.inventorymanagement.Repositories.InventoryTransactionsRepository;
import com.edupack.inventorymanagement.services.*;
import com.edupack.inventorymanagement.services.commands.CreateStockTransaction;
import com.edupack.inventorymanagement.services.commands.CreateStockTransfer;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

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
    @Transactional
    public InventoryTransaction create(CreateStockTransaction createStockTransaction) {
        validateTransaction(createStockTransaction, false);
        return persist(createStockTransaction);
    }

    @Override
    @Transactional
    public InventoryTransaction createAdjustmentTransaction(CreateStockTransaction createStockTransaction) {
        validateTransaction(createStockTransaction, true);
        return persist(createStockTransaction);
    }

    private InventoryTransaction persist(CreateStockTransaction createStockTransaction) {
        try {
            val product = requireProduct(createStockTransaction.getProduct());
            val warehouse = requireWarehouse(createStockTransaction.getWarehouse());
            val destWarehouse = createStockTransaction.getDestWarehouse() == null
                    ? null
                    : requireWarehouse(createStockTransaction.getDestWarehouse());
            InventoryTransactionType transactionType = createStockTransaction.getTransactionType();

            if (transactionType == InventoryTransactionType.TRANSFER) {
                validateTransfer(product.getId(), warehouse, destWarehouse, createStockTransaction.getQuantity());
            }

            val transaction = InventoryTransaction.fromCommand(createStockTransaction);
            transaction.setProduct(product);
            transaction.setWarehouse(warehouse);
            transaction.setDestWarehouse(destWarehouse);

            InventoryPurchaseOrder purchaseOrder = resolvePurchaseOrder(
                    createStockTransaction.getPurchaseOrderReference());
            if (purchaseOrder != null) {
                transaction.setPurchaseOrderReference(purchaseOrder);
            }
            InventorySalesOrder salesOrder = resolveSalesOrder(createStockTransaction.getSalesOrderReference());
            if (salesOrder != null) {
                transaction.setSalesOrderReference(salesOrder);
            }

            applyValuation(transaction, product);
            return inventoryTransactionsRepository.save(transaction);
        } catch (InvalidRequestException | RecordNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidRequestException("Error creating record: " + ex.getMessage());
        }
    }

    @Override
    @Transactional
    public InventoryTransaction update(CreateStockTransaction createStockTransaction) {
        if (createStockTransaction == null || createStockTransaction.getId() == null) {
            throw new InvalidRequestException("Transaction id is required");
        }
        validateTransaction(createStockTransaction, false);
        try {
            val transaction = inventoryTransactionsRepository.findById(createStockTransaction.getId())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Transaction not found: " + createStockTransaction.getId()));
            val product = requireProduct(createStockTransaction.getProduct());
            val warehouse = requireWarehouse(createStockTransaction.getWarehouse());
            val destWarehouse = createStockTransaction.getDestWarehouse() == null
                    ? null
                    : requireWarehouse(createStockTransaction.getDestWarehouse());
            InventoryTransactionType transactionType = createStockTransaction.getTransactionType();

            if (transactionType == InventoryTransactionType.TRANSFER) {
                validateTransfer(product.getId(), warehouse, destWarehouse, createStockTransaction.getQuantity());
            }

            transaction.update(createStockTransaction);
            transaction.setProduct(product);
            transaction.setWarehouse(warehouse);
            transaction.setDestWarehouse(destWarehouse);
            transaction.setPurchaseOrderReference(resolvePurchaseOrder(
                    createStockTransaction.getPurchaseOrderReference()));
            transaction.setSalesOrderReference(resolveSalesOrder(
                    createStockTransaction.getSalesOrderReference()));
            applyValuation(transaction, product);
            return inventoryTransactionsRepository.save(transaction);
        } catch (InvalidRequestException | RecordNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    protected Class<InventoryTransaction> getEntityClass() {
        return InventoryTransaction.class;
    }

    @Override
    public Page<InventoryTransaction> findByProductId(Long productId, Pageable pageable) {
        return inventoryTransactionsRepository.findByProduct_Id(productId, pageable);
    }

    @Override
    public int getOnHandQuantity(Long productId, Long warehouseId) {
        if (productId == null) {
            throw new InvalidRequestException("Product is required");
        }
        if (warehouseId == null) {
            throw new InvalidRequestException("Warehouse is required");
        }
        Long quantity = inventoryTransactionsRepository.sumNetQuantityByProductAndWarehouse(
                productId, warehouseId,
                InventoryTransactionType.PURCHASE, InventoryTransactionType.SALE,
                InventoryTransactionType.ADJUSTMENT, InventoryTransactionType.TRANSFER);
        return quantity == null ? 0 : quantity.intValue();
    }

    @Override
    public int getOnHandQuantity(Long productId) {
        if (productId == null) {
            throw new InvalidRequestException("Product is required");
        }
        Long quantity = inventoryTransactionsRepository.sumNetQuantityByProduct(
                productId,
                InventoryTransactionType.PURCHASE, InventoryTransactionType.SALE,
                InventoryTransactionType.ADJUSTMENT, InventoryTransactionType.TRANSFER);
        return quantity == null ? 0 : quantity.intValue();
    }

    @Override
    public List<InventoryProduct> findLowStockProducts() {
        Map<Long, Long> onHandByProduct = new HashMap<>();
        for (Object[] row : inventoryTransactionsRepository.sumNetQuantityGroupedByProduct(
                InventoryTransactionType.PURCHASE, InventoryTransactionType.SALE,
                InventoryTransactionType.ADJUSTMENT, InventoryTransactionType.TRANSFER)) {
            if (row[0] != null) {
                long quantity = row[1] == null ? 0L : ((Number) row[1]).longValue();
                onHandByProduct.put((Long) row[0], quantity);
            }
        }

        Collection<InventoryProduct> products = inventoryProductService.findAll();
        List<InventoryProduct> lowStock = new ArrayList<>();
        for (InventoryProduct product : products) {
            if (product.isDeleted() || product.getReorderLevel() == null) {
                continue;
            }
            long onHand = onHandByProduct.getOrDefault(product.getId(), 0L);
            if (onHand <= product.getReorderLevel()) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }

    @Override
    @Transactional
    public InventoryTransaction transfer(CreateStockTransfer createStockTransfer) {
        if (createStockTransfer == null) {
            throw new InvalidRequestException("Transfer details are required");
        }
        if (createStockTransfer.getProductId() == null) {
            throw new InvalidRequestException("Product is required");
        }
        if (createStockTransfer.getFromWarehouseId() == null) {
            throw new InvalidRequestException("Source warehouse is required");
        }
        if (createStockTransfer.getToWarehouseId() == null) {
            throw new InvalidRequestException("Destination warehouse is required");
        }
        if (createStockTransfer.getQuantity() == null || createStockTransfer.getQuantity() <= 0) {
            throw new InvalidRequestException("Transfer quantity must be greater than zero");
        }
        try {
            val product = requireProduct(createStockTransfer.getProductId());
            val fromWarehouse = requireWarehouse(createStockTransfer.getFromWarehouseId());
            val toWarehouse = requireWarehouse(createStockTransfer.getToWarehouseId());
            validateTransfer(product.getId(), fromWarehouse, toWarehouse, createStockTransfer.getQuantity());

            val transaction = new InventoryTransaction();
            transaction.setTransactionType(InventoryTransactionType.TRANSFER);
            transaction.setProduct(product);
            transaction.setWarehouse(fromWarehouse);
            transaction.setDestWarehouse(toWarehouse);
            transaction.setQuantity(createStockTransfer.getQuantity());
            applyValuation(transaction, product);
            return inventoryTransactionsRepository.save(transaction);
        } catch (InvalidRequestException | RecordNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidRequestException("Error creating transfer: " + ex.getMessage());
        }
    }

    private void validateTransaction(CreateStockTransaction createStockTransaction, boolean allowNegativeAdjustment) {
        if (createStockTransaction == null) {
            throw new InvalidRequestException("Transaction details are required");
        }
        if (createStockTransaction.getTransactionType() == null) {
            throw new InvalidRequestException("Transaction type is required");
        }
        if (createStockTransaction.getProduct() == null) {
            throw new InvalidRequestException("Product is required");
        }
        if (createStockTransaction.getWarehouse() == null) {
            throw new InvalidRequestException("Warehouse is required");
        }
        Integer quantity = createStockTransaction.getQuantity();
        if (quantity == null || quantity == 0) {
            throw new InvalidRequestException("Quantity must be provided and cannot be zero");
        }
        if (quantity < 0 && !(allowNegativeAdjustment
                && createStockTransaction.getTransactionType() == InventoryTransactionType.ADJUSTMENT)) {
            throw new InvalidRequestException("Quantity must be greater than zero");
        }
    }

    private void validateTransfer(Long productId, InventoryWarehouse fromWarehouse,
            InventoryWarehouse toWarehouse, Integer quantity) {
        if (toWarehouse == null) {
            throw new InvalidRequestException("Destination warehouse is required for a transfer");
        }
        if (fromWarehouse.getId() != null && fromWarehouse.getId().equals(toWarehouse.getId())) {
            throw new InvalidRequestException("Source and destination warehouses must be different");
        }
        int onHand = getOnHandQuantity(productId, fromWarehouse.getId());
        if (quantity > onHand) {
            throw new InvalidRequestException("Insufficient stock available at the source warehouse");
        }
    }

    private void applyValuation(InventoryTransaction transaction, InventoryProduct product) {
        BigDecimal costPrice = transaction.getCostPrice();
        if (costPrice == null) {
            costPrice = product.getCostPrice() != null ? product.getCostPrice() : BigDecimal.ZERO;
            transaction.setCostPrice(costPrice);
        }
        if (transaction.getTotalValue() == null && transaction.getQuantity() != null) {
            transaction.setTotalValue(costPrice.multiply(
                    BigDecimal.valueOf(Math.abs((long) transaction.getQuantity()))));
        }
    }

    private InventoryProduct requireProduct(Long productId) {
        try {
            return inventoryProductService.findById(productId);
        } catch (NoSuchElementException ex) {
            throw new RecordNotFoundException("Product not found: " + productId);
        }
    }

    private InventoryWarehouse requireWarehouse(Long warehouseId) {
        try {
            return inventoryWarehouseService.findById(warehouseId);
        } catch (NoSuchElementException ex) {
            throw new RecordNotFoundException("Warehouse not found: " + warehouseId);
        }
    }

    private InventoryPurchaseOrder resolvePurchaseOrder(Long purchaseOrderId) {
        if (purchaseOrderId == null) {
            return null;
        }
        try {
            return inventoryPurchaseOrderService.findById(purchaseOrderId);
        } catch (NoSuchElementException ex) {
            throw new RecordNotFoundException("Purchase order not found: " + purchaseOrderId);
        }
    }

    private InventorySalesOrder resolveSalesOrder(Long salesOrderId) {
        if (salesOrderId == null) {
            return null;
        }
        try {
            return inventorySalesOrderService.findById(salesOrderId);
        } catch (NoSuchElementException ex) {
            throw new RecordNotFoundException("Sales order not found: " + salesOrderId);
        }
    }
}
