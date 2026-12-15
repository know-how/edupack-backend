package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventoryValuation;
import com.edupack.inventorymanagement.Repositories.InventoryValuationRepository;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.InventoryTransactionsService;
import com.edupack.inventorymanagement.services.InventoryValuationService;
import com.edupack.inventorymanagement.services.commands.CreateInventoryValuation;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;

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
    private final InventoryTransactionsService inventoryTransactionsService;

    public InventoryValuationServiceImpl(InventoryValuationRepository inventoryValuationRepository,
            InventoryProductService inventoryProductService,
            InventoryTransactionsService inventoryTransactionsService) {
        super(inventoryValuationRepository);
        this.inventoryValuationRepository = inventoryValuationRepository;
        this.inventoryProductService = inventoryProductService;
        this.inventoryTransactionsService = inventoryTransactionsService;
    }

    @Override
    public InventoryValuation create(CreateInventoryValuation createInventoryValuation) {
        if (createInventoryValuation == null || createInventoryValuation.getProduct() == null) {
            throw new InvalidRequestException("Product is required");
        }
        try{
            val product = requireProduct(createInventoryValuation.getProduct());
            val valuation = InventoryValuation.fromCommand(createInventoryValuation);
            valuation.setProduct(product);
            return inventoryValuationRepository.save(valuation);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record: " + ex.getMessage());
        }
    }

    @Override
    public InventoryValuation update(CreateInventoryValuation createInventoryValuation) {
        if (createInventoryValuation == null || createInventoryValuation.getId() == null) {
            throw new InvalidRequestException("Valuation id is required");
        }
        try{
            val valuation = inventoryValuationRepository.findById(createInventoryValuation.getId())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Valuation not found: " + createInventoryValuation.getId()));
            if (createInventoryValuation.getProduct() != null) {
                valuation.setProduct(requireProduct(createInventoryValuation.getProduct()));
            }
            valuation.update(createInventoryValuation);
            return inventoryValuationRepository.save(valuation);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    @Transactional
    public List<InventoryValuation> recalculate() {
        Collection<InventoryProduct> products = inventoryProductService.findAll();
        List<InventoryValuation> valuations = new ArrayList<>();
        for (InventoryProduct product : products) {
            if (product.isDeleted()) {
                continue;
            }
            int quantityOnHand = inventoryTransactionsService.getOnHandQuantity(product.getId());
            BigDecimal costPrice = product.getCostPrice() != null ? product.getCostPrice() : BigDecimal.ZERO;
            BigDecimal totalValue = costPrice.multiply(BigDecimal.valueOf(quantityOnHand));

            InventoryValuation valuation = inventoryValuationRepository.findFirstByProduct_Id(product.getId())
                    .orElseGet(InventoryValuation::new);
            valuation.setProduct(product);
            valuation.setItemDescription(resolveDescription(product));
            valuation.setQuantityOnHand(quantityOnHand);
            valuation.setCostPrice(costPrice);
            valuation.setTotalValue(totalValue);
            valuations.add(inventoryValuationRepository.save(valuation));
        }
        return valuations;
    }

    @Override
    protected Class<InventoryValuation> getEntityClass() {
        return InventoryValuation.class;
    }

    private String resolveDescription(InventoryProduct product) {
        if (product.getDescription() != null && !product.getDescription().isBlank()) {
            return product.getDescription();
        }
        return product.getItemName();
    }

    private InventoryProduct requireProduct(Long productId) {
        try{
            return inventoryProductService.findById(productId);
        }catch (NoSuchElementException ex){
            throw new RecordNotFoundException("Product not found: " + productId);
        }
    }
}
