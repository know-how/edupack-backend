package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Repositories.InventoryProductRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.commands.CreateProduct;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 09/10/2023
 */
public class InventoryProductServiceImpl extends DomainServiceImpl<InventoryProduct, CreateProduct,CreateProduct> implements
        InventoryProductService {
    private final InventoryProductRepository inventoryProductRepository;

    public InventoryProductServiceImpl(InventoryProductRepository inventoryProductRepository) {
        super(inventoryProductRepository);
        this.inventoryProductRepository = inventoryProductRepository;
    }

    @Override
    public InventoryProduct create(CreateProduct createProduct) {
        try{

            return inventoryProductRepository.save(product);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating item");
        }
    }

    @Override
    public InventoryProduct update(CreateProduct createProduct) {
        return null;
    }

    @Override
    protected Class<InventoryProduct> getEntityClass() {
        return null;
    }
}
