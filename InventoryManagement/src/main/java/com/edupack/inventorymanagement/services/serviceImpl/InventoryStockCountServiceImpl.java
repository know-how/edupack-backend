package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryStockCount;
import com.edupack.inventorymanagement.Repositories.InventoryStockCountRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.InventoryStockCountService;
import com.edupack.inventorymanagement.services.InventoryWarehouseService;
import com.edupack.inventorymanagement.services.commands.CreateStockCount;
import lombok.val;

import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 10/10/2023
 */
@Service
public class InventoryStockCountServiceImpl
        extends DomainServiceImpl<InventoryStockCount, CreateStockCount, CreateStockCount> implements
        InventoryStockCountService {

    private final InventoryStockCountRepository inventoryStockCountRepository;
    private final InventoryWarehouseService inventoryWarehouseService;
    private final InventoryProductService inventoryProductService;

    public InventoryStockCountServiceImpl(InventoryStockCountRepository inventoryStockCountRepository,
            InventoryWarehouseService inventoryWarehouseService, InventoryProductService inventoryProductService) {
        super(inventoryStockCountRepository);
        this.inventoryStockCountRepository = inventoryStockCountRepository;
        this.inventoryWarehouseService = inventoryWarehouseService;
        this.inventoryProductService = inventoryProductService;
    }

    @Override
    public InventoryStockCount create(CreateStockCount createStockCount) {
        try {
            val warehouse = inventoryWarehouseService.findById(createStockCount.getWarehouse());
            val product = inventoryProductService.findById(createStockCount.getProduct());
            val stockCount = InventoryStockCount.fromCommand(createStockCount);
            stockCount.setWarehouse(warehouse);
            stockCount.setProduct(product);
            return inventoryStockCountRepository.save(stockCount);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error creating record " + ex);
        }
    }

    @Override
    public InventoryStockCount update(CreateStockCount createStockCount) {
        return null;
    }

    @Override
    protected Class<InventoryStockCount> getEntityClass() {
        return null;
    }
}
