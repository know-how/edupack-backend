package com.edupack.inventorymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.inventorymanagement.Models.InventoryCustomer;
import com.edupack.inventorymanagement.Repositories.InventoryCustomerRepository;
import com.edupack.inventorymanagement.services.InventoryCustomerService;
import com.edupack.inventorymanagement.services.commands.CreateCustomer;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.serviceImpl
 * @Date 09/10/2023
 */
@Service
public class InventoryCustomerServiceImpl extends DomainServiceImpl<InventoryCustomer, CreateCustomer,CreateCustomer> implements
        InventoryCustomerService {

    private final InventoryCustomerRepository inventoryCustomerRepository;

    public InventoryCustomerServiceImpl(InventoryCustomerRepository inventoryCustomerRepository) {
        super(inventoryCustomerRepository);
        this.inventoryCustomerRepository = inventoryCustomerRepository;
    }

    @Override
    public InventoryCustomer create(CreateCustomer createCustomer) {
        if (createCustomer == null) {
            throw new InvalidRequestException("Customer details are required");
        }
        try{
            if (inventoryCustomerRepository.existsByCustomerCode(createCustomer.getCustomerCode())) {
                throw new InvalidRequestException("Customer with that code already exists");
            }
            val customer = InventoryCustomer.fromCommand(createCustomer);
            return inventoryCustomerRepository.save(customer);
        }catch (InvalidRequestException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record: " + ex.getMessage());
        }
    }

    @Override
    public InventoryCustomer update(CreateCustomer createCustomer) {
        if (createCustomer == null || createCustomer.getId() == null) {
            throw new InvalidRequestException("Customer id is required");
        }
        try{
            val customer = inventoryCustomerRepository.findById(createCustomer.getId())
                    .orElseThrow(() -> new RecordNotFoundException("Customer not found: " + createCustomer.getId()));
            if (inventoryCustomerRepository.existsByCustomerCodeAndIdIsNot(
                    createCustomer.getCustomerCode(), createCustomer.getId())) {
                throw new InvalidRequestException("Customer with that code already exists");
            }
            customer.update(createCustomer);
            return inventoryCustomerRepository.save(customer);
        }catch (InvalidRequestException | RecordNotFoundException ex){
            throw ex;
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record: " + ex.getMessage());
        }
    }

    @Override
    protected Class<InventoryCustomer> getEntityClass() {
        return InventoryCustomer.class;
    }
}
