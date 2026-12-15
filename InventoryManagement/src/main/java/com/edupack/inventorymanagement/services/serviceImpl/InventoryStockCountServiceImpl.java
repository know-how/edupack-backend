package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventoryStockCount;
import com.edupack.inventorymanagement.Models.InventoryWarehouse;
import com.edupack.inventorymanagement.Repositories.InventoryStockCountRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.InventoryStockCountService;
import com.edupack.inventorymanagement.services.InventoryTransactionsService;
import com.edupack.inventorymanagement.services.InventoryWarehouseService;
import com.edupack.inventorymanagement.services.commands.CreateStockCount;
import lombok.val;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.NoSuchElementException;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 10/10/2023
 */
@Service
@Transactional
public class InventoryStockCountServiceImpl
        extends DomainServiceImpl<InventoryStockCount, CreateStockCount, CreateStockCount> implements
        InventoryStockCountService {

    private final InventoryStockCountRepository inventoryStockCountRepository;
    private final InventoryWarehouseService inventoryWarehouseService;
    private final InventoryProductService inventoryProductService;
    private final InventoryTransactionsService inventoryTransactionsService;

    public InventoryStockCountServiceImpl(InventoryStockCountRepository inventoryStockCountRepository,
            InventoryWarehouseService inventoryWarehouseService, InventoryProductService inventoryProductService,
            InventoryTransactionsService inventoryTransactionsService) {
        super(inventoryStockCountRepository);
        this.inventoryStockCountRepository = inventoryStockCountRepository;
        this.inventoryWarehouseService = inventoryWarehouseService;
        this.inventoryProductService = inventoryProductService;
        this.inventoryTransactionsService = inventoryTransactionsService;
    }

    @Override
    public InventoryStockCount create(CreateStockCount createStockCount) {
        validate(createStockCount);
        try {
            val warehouse = requireWarehouse(createStockCount.getWarehouse());
            val product = requireProduct(createStockCount.getProduct());
            val stockCount = InventoryStockCount.fromCommand(createStockCount);
            stockCount.setWarehouse(warehouse);
            stockCount.setProduct(product);
            if (stockCount.getCountDate() == null) {
                stockCount.setCountDate(LocalDate.now());
            }
            applyCounts(stockCount, product.getId(), warehouse.getId());
            return inventoryStockCountRepository.save(stockCount);
        } catch (InvalidRequestException | RecordNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidRequestException("Error creating record: " + ex.getMessage());
        }
    }

    @Override
    public InventoryStockCount update(CreateStockCount createStockCount) {
        if (createStockCount == null || createStockCount.getId() == null) {
            throw new InvalidRequestException("Stock count id is required");
        }
        validate(createStockCount);
        try {
            val stockCount = inventoryStockCountRepository.findById(createStockCount.getId())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Stock count not found: " + createStockCount.getId()));
            val warehouse = requireWarehouse(createStockCount.getWarehouse());
            val product = requireProduct(createStockCount.getProduct());
            stockCount.update(createStockCount);
            stockCount.setWarehouse(warehouse);
            stockCount.setProduct(product);
            if (stockCount.getCountDate() == null) {
                stockCount.setCountDate(LocalDate.now());
            }
            applyCounts(stockCount, product.getId(), warehouse.getId());
            return inventoryStockCountRepository.save(stockCount);
        } catch (InvalidRequestException | RecordNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    protected Class<InventoryStockCount> getEntityClass() {
        return InventoryStockCount.class;
    }

    private void validate(CreateStockCount createStockCount) {
        if (createStockCount == null) {
            throw new InvalidRequestException("Stock count details are required");
        }
        if (createStockCount.getWarehouse() == null) {
            throw new InvalidRequestException("Warehouse is required");
        }
        if (createStockCount.getProduct() == null) {
            throw new InvalidRequestException("Product is required");
        }
        if (createStockCount.getPhysicalCountQuantity() == null
                || createStockCount.getPhysicalCountQuantity() < 0) {
            throw new InvalidRequestException("Physical count quantity cannot be negative");
        }
    }

    private void applyCounts(InventoryStockCount stockCount, Long productId, Long warehouseId) {
        int systemQuantity = inventoryTransactionsService.getOnHandQuantity(productId, warehouseId);
        int physicalQuantity = stockCount.getPhysicalCountQuantity();
        stockCount.setSystemCountQuantity(systemQuantity);
        stockCount.setDiscrepancy(physicalQuantity - systemQuantity);
    }

    private InventoryWarehouse requireWarehouse(Long warehouseId) {
        try {
            return inventoryWarehouseService.findById(warehouseId);
        } catch (NoSuchElementException ex) {
            throw new RecordNotFoundException("Warehouse not found: " + warehouseId);
        }
    }

    private InventoryProduct requireProduct(Long productId) {
        try {
            return inventoryProductService.findById(productId);
        } catch (NoSuchElementException ex) {
            throw new RecordNotFoundException("Product not found: " + productId);
        }
    }
}
