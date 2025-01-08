package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryValuation;
import com.edupack.inventorymanagement.Repositories.InventoryValuationRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.InventoryValuationService;
import com.edupack.inventorymanagement.services.commands.CreateInventoryValuation;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 09/10/2023
 */
@Service
public class InventoryValuationServiceImpl extends DomainServiceImpl<InventoryValuation, CreateInventoryValuation,CreateInventoryValuation> implements
        InventoryValuationService {

    private final InventoryValuationRepository inventoryValuationRepository;
    private final InventoryProductService inventoryProductService;

    public InventoryValuationServiceImpl(InventoryValuationRepository inventoryValuationRepository, InventoryProductService inventoryProductService) {
        super(inventoryValuationRepository);
        this.inventoryValuationRepository = inventoryValuationRepository;
        this.inventoryProductService = inventoryProductService;
    }

    @Override
    public InventoryValuation create(CreateInventoryValuation createInventoryValuation) {
        try{
            val product =inventoryProductService.findById(createInventoryValuation.getProduct());
            val valuation = InventoryValuation.fromCommand(createInventoryValuation);
            valuation.setProduct(product);
            return inventoryValuationRepository.save(valuation);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record "+ex);
        }
    }

    @Override
    public InventoryValuation update(CreateInventoryValuation createInventoryValuation) {
        return null;
    }

    @Override
    protected Class<InventoryValuation> getEntityClass() {
        return null;
    }
}
