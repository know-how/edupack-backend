package com.edupack.procurement.orders.service.serviceImpl;

import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.orders.models.ProcurementOrderStage;
import com.edupack.procurement.orders.repositories.OrderStageRepository;
import com.edupack.procurement.orders.service.OrderStageService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.orders.service.serviceImpl
 * @Date 16/11/2022
 */
@Slf4j
public class OrderStageServiceImpl extends DomainServiceImpl<ProcurementOrderStage, CreateStage, CreateStage> implements
        OrderStageService {
    /* Created by knowhow on 16/11/2022 */

    private final OrderStageRepository orderStageRepository;

    public OrderStageServiceImpl(OrderStageRepository orderStageRepository) {
        super(orderStageRepository);
        this.orderStageRepository = orderStageRepository;
    }


    @Override
    public ProcurementOrderStage create(CreateStage createStage) {
        try {
            validate(createStage);
            if(orderStageRepository.existsByName(createStage.getName())){
                throw new InvalidRequestException("Stage already exists");
            }
            val stage = ProcurementOrderStage.fromCommand(createStage);
            orderStageRepository.save(stage);
            return  stage;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementOrderStage update(CreateStage updateStage) {
        try {
            validate(updateStage);
            if(orderStageRepository.existsByNameAndIdIsNot(updateStage.getName(), updateStage.getId())){
                throw new InvalidRequestException("Department already exists");
            }
            val stage = findById(updateStage.getId());
            stage.update(updateStage);
            return orderStageRepository.save(stage);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<ProcurementOrderStage> getEntityClass() {
        return null;
    }
}
 