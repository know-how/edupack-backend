package com.edupack.procurement.comparative.service.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.comparative.Models.ProcurementComparativeWeight;
import com.edupack.procurement.comparative.Repositories.ProcurementComparativeWeightRepository;
import com.edupack.procurement.comparative.service.ProcurementComparativeWeightService;
import com.edupack.procurement.comparative.service.commads.CreateComparativeWeight;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.procurement.comparative.service.serviceImpl
 * @Date 24/10/2023
 */
@Service
public class ProcurementComparativeWeightServiceImpl extends DomainServiceImpl<ProcurementComparativeWeight, CreateComparativeWeight,CreateComparativeWeight> implements
        ProcurementComparativeWeightService {

    private final ProcurementComparativeWeightRepository procurementComparativeWeightRepository;

    public ProcurementComparativeWeightServiceImpl(ProcurementComparativeWeightRepository procurementComparativeWeightRepository) {
        super(procurementComparativeWeightRepository);
        this.procurementComparativeWeightRepository = procurementComparativeWeightRepository;
    }

    @Override
    public ProcurementComparativeWeight create(CreateComparativeWeight createComparativeWeight) {
        try{
            if(procurementComparativeWeightRepository.existsByName(createComparativeWeight.getName())){
                throw new InvalidRequestException("Record already existx");
            }
            val weight = ProcurementComparativeWeight.fromCommand(createComparativeWeight);
            return procurementComparativeWeightRepository.save(weight);
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to create record : "+ex);
        }
    }

    @Override
    public ProcurementComparativeWeight update(CreateComparativeWeight createComparativeWeight) {
        try{
            if(procurementComparativeWeightRepository.existsByNameAndIdIsNot(createComparativeWeight.getName(), createComparativeWeight.getId())){
                throw new InvalidRequestException("Record already existx");
            }
            val weight = findById(createComparativeWeight.getId());
            weight.update(createComparativeWeight);
            return procurementComparativeWeightRepository.save(weight);
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to update record : "+ex);
        }
    }

    @Override
    protected Class<ProcurementComparativeWeight> getEntityClass() {
       return null;
    }
}
