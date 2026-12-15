package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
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
        if (createWarehouse == null) {
            throw new InvalidRequestException("Warehouse details are required");
        }
        try{
            if (inventoryWarehouseRepository.existsByCode(createWarehouse.getCode())){
                throw new InvalidRequestException("Warehouse with that code already exists");
            }
            val warehouse = InventoryWarehouse.fromCommand(createWarehouse);
            return inventoryWarehouseRepository.save(warehouse);
        }catch (InvalidRequestException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to create record: " + ex.getMessage());
        }
    }

    @Override
    public InventoryWarehouse update(CreateWarehouse createWarehouse) {
        if (createWarehouse == null || createWarehouse.getId() == null) {
            throw new InvalidRequestException("Warehouse id is required");
        }
        try{
            if (inventoryWarehouseRepository.existsByCodeAndIdIsNot(createWarehouse.getCode(), createWarehouse.getId())){
                throw new InvalidRequestException("Warehouse with that code already exists");
            }
            val warehouse = inventoryWarehouseRepository.findById(createWarehouse.getId())
                    .orElseThrow(() -> new RecordNotFoundException("Warehouse not found: " + createWarehouse.getId()));
            warehouse.update(createWarehouse);
            return inventoryWarehouseRepository.save(warehouse);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    protected Class<InventoryWarehouse> getEntityClass() {
        return InventoryWarehouse.class;
    }
}
