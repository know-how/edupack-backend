package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryWarehouse;
import com.edupack.inventorymanagement.Repositories.InventoryWarehouseRepository;
import com.edupack.inventorymanagement.services.InventoryWarehouseService;
import com.edupack.inventorymanagement.services.commands.CreateWarehouse;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 09/10/2023
 */
@Service
@Slf4j
public class InventoryWarehouseServiceImpl extends DomainServiceImpl<InventoryWarehouse, CreateWarehouse,CreateWarehouse> implements
        InventoryWarehouseService {

    private final InventoryWarehouseRepository inventoryWarehouseRepository;

    public InventoryWarehouseServiceImpl(InventoryWarehouseRepository inventoryWarehouseRepository) {
        super(inventoryWarehouseRepository);
        this.inventoryWarehouseRepository = inventoryWarehouseRepository;
    }

    @Override
    public InventoryWarehouse create(CreateWarehouse createWarehouse) {
        try{
            if (inventoryWarehouseRepository.existsByCode(createWarehouse.getCode())){
                throw new InvalidRequestException("Warehouse with that code already exists");
            }
            val warehouse = InventoryWarehouse.fromCommand(createWarehouse);
            inventoryWarehouseRepository.save(warehouse);
            return warehouse;
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to create record "+ ex);
        }
    }

    @Override
    public InventoryWarehouse update(CreateWarehouse createWarehouse) {
        try{
            if (inventoryWarehouseRepository.existsByCodeAndIdIsNot(createWarehouse.getCode(), createWarehouse.getId())){
                throw new InvalidRequestException("Warehouse already existx");
            }
            val warehouse = findById(createWarehouse.getId());
            warehouse.update(createWarehouse);
            return inventoryWarehouseRepository.save(warehouse);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record "+ ex);
        }
    }

    @Override
    protected Class<InventoryWarehouse> getEntityClass() {
        return null;
    }
}
