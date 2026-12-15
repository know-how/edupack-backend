package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Repositories.InventoryProductRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.commands.CreateProduct;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 09/10/2023
 */
@Service
public class InventoryProductServiceImpl extends DomainServiceImpl<InventoryProduct, CreateProduct,CreateProduct> implements
        InventoryProductService {
    private final InventoryProductRepository inventoryProductRepository;

    public InventoryProductServiceImpl(InventoryProductRepository inventoryProductRepository) {
        super(inventoryProductRepository);
        this.inventoryProductRepository = inventoryProductRepository;
    }

    @Override
    public InventoryProduct create(CreateProduct createProduct) {
        if (createProduct == null) {
            throw new InvalidRequestException("Product details are required");
        }
        try{
            if(inventoryProductRepository.existsByItemCode(createProduct.getItemCode())){
                throw new InvalidRequestException("Product already exists");
            }
            val product = InventoryProduct.fromCommand(createProduct);
            return inventoryProductRepository.save(product);
        }catch (InvalidRequestException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating item: " + ex.getMessage());
        }
    }

    @Override
    public InventoryProduct update(CreateProduct createProduct) {
        if (createProduct == null || createProduct.getId() == null) {
            throw new InvalidRequestException("Product id is required");
        }
        try{
            if(inventoryProductRepository.existsByItemCodeAndIdIsNot(createProduct.getItemCode(), createProduct.getId())){
                throw new InvalidRequestException("Product already exists");
            }
            val product = inventoryProductRepository.findById(createProduct.getId())
                    .orElseThrow(() -> new RecordNotFoundException("Product not found: " + createProduct.getId()));
            product.update(createProduct);
            return inventoryProductRepository.save(product);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    protected Class<InventoryProduct> getEntityClass() {
        return InventoryProduct.class;
    }

    @Override
    public List<InventoryProduct> getProductsByIds(List<Long> id) {
        if (id == null || id.isEmpty()) {
            return Collections.emptyList();
        }
        return inventoryProductRepository.findByIdIn(id);
    }
}
