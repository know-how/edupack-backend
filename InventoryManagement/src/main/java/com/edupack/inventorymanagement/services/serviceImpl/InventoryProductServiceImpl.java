package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Repositories.InventoryProductRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.commands.CreateProduct;
import lombok.val;
import org.springframework.stereotype.Service;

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
        try{
            if(inventoryProductRepository.existsByItemCode(createProduct.getItemCode())){
                throw new InvalidRequestException("Product Already exists");
            }
            val product = InventoryProduct.fromCommand(createProduct);
            return inventoryProductRepository.save(product);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating item");
        }
    }

    @Override
    public InventoryProduct update(CreateProduct createProduct) {
        try{
            if(inventoryProductRepository.existsByItemCodeAndIdIsNot(createProduct.getItemCode(), createProduct.getId())){
                throw new InvalidRequestException("Product already exist");
            }
            val product = findById(createProduct.getId());
            product.update(createProduct);
            return inventoryProductRepository.save(product);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<InventoryProduct> getEntityClass() {
        return null;
    }

    @Override
    public List<InventoryProduct> getProductsByIds(List<Long> id) {
        try{
            return inventoryProductRepository.findByIdIn(id);
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to get list of earnings");
        }
    }
}
