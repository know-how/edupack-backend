package com.edupack.procurement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.Model.ProcurementConfiguration;
import com.edupack.procurement.Model.ProcurementFundType;
import com.edupack.procurement.Model.ProcurementItemUnit;
import com.edupack.procurement.Repositories.ProcurementConfigurationRepository;
import com.edupack.procurement.Repositories.ProcurementFundTypeRepository;
import com.edupack.procurement.Repositories.ProcurementItemUnitRepository;
import com.edupack.procurement.Repositories.ProcurementRequisitionLineRepository;
import com.edupack.procurement.services.ProcurementConfigurationService;
import com.edupack.procurement.services.commands.CreateFundTypeCommand;
import com.edupack.procurement.services.commands.CreateItemUnitCommand;
import com.edupack.procurement.services.commands.UpdateFundTypeCommand;
import com.edupack.procurement.services.commands.UpdateItemUnitCommand;
import com.edupack.procurement.services.commands.UpdateProcurementConfigurationCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProcurementConfigurationServiceImpl implements ProcurementConfigurationService {

    private final ProcurementConfigurationRepository configurationRepository;
    private final ProcurementItemUnitRepository itemUnitRepository;
    private final ProcurementFundTypeRepository fundTypeRepository;
    private final ProcurementRequisitionLineRepository requisitionLineRepository;

    @Override
    public ProcurementConfiguration getConfiguration() {
        return configurationRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> configurationRepository.save(new ProcurementConfiguration()));
    }

    @Override
    public ProcurementConfiguration updateConfiguration(UpdateProcurementConfigurationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Configuration payload is required");
        }
        ProcurementConfiguration configuration = getConfiguration();
        configuration.setGoodsThreshold(command.goodsThreshold());
        configuration.setConstructionThreshold(command.constructionThreshold());
        configuration.setServicesThreshold(command.servicesThreshold());
        configuration.setHoldThreshold(command.holdThreshold());
        return configurationRepository.save(configuration);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementItemUnit> listItemUnits() {
        return itemUnitRepository.findByDeletedFalseOrderByUnitAsc();
    }

    @Override
    public ProcurementItemUnit createItemUnit(CreateItemUnitCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Item unit payload is required");
        }
        String unit = requiredText(command.unit(), "Item unit");
        if (itemUnitRepository.existsByUnitIgnoreCaseAndDeletedFalse(unit)) {
            throw new InvalidRequestException("Item unit " + unit + " already exists");
        }
        ProcurementItemUnit itemUnit = new ProcurementItemUnit();
        itemUnit.setUnit(unit);
        itemUnit.setCode(trimToNull(command.code()));
        return itemUnitRepository.save(itemUnit);
    }

    @Override
    public ProcurementItemUnit updateItemUnit(Long id, UpdateItemUnitCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Item unit update payload is required");
        }
        ProcurementItemUnit itemUnit = requireItemUnit(id);
        String unit = requiredText(command.unit(), "Item unit");
        itemUnitRepository.findByUnitIgnoreCaseAndDeletedFalse(unit)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("Item unit " + unit + " already exists");
                });
        itemUnit.setUnit(unit);
        itemUnit.setCode(trimToNull(command.code()));
        return itemUnitRepository.save(itemUnit);
    }

    @Override
    public void deleteItemUnit(Long id) {
        ProcurementItemUnit itemUnit = requireItemUnit(id);
        if (requisitionLineRepository.existsByItemUnit_Id(id)) {
            throw new InvalidRequestException("Item unit " + itemUnit.getUnit()
                    + " cannot be deleted because it is used by procurement requisition lines");
        }
        itemUnit.setDeleted(true);
        itemUnit.setActive(false);
        itemUnitRepository.save(itemUnit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementFundType> listFundTypes() {
        return fundTypeRepository.findByDeletedFalseOrderByDescriptionAsc();
    }

    @Override
    public ProcurementFundType createFundType(CreateFundTypeCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Fund type payload is required");
        }
        String description = requiredText(command.description(), "Fund type description");
        if (fundTypeRepository.existsByDescriptionIgnoreCaseAndDeletedFalse(description)) {
            throw new InvalidRequestException("Fund type " + description + " already exists");
        }
        ProcurementFundType fundType = new ProcurementFundType();
        fundType.setDescription(description);
        return fundTypeRepository.save(fundType);
    }

    @Override
    public ProcurementFundType updateFundType(Long id, UpdateFundTypeCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Fund type update payload is required");
        }
        ProcurementFundType fundType = requireFundType(id);
        String description = requiredText(command.description(), "Fund type description");
        fundTypeRepository.findByDescriptionIgnoreCaseAndDeletedFalse(description)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("Fund type " + description + " already exists");
                });
        fundType.setDescription(description);
        return fundTypeRepository.save(fundType);
    }

    @Override
    public void deleteFundType(Long id) {
        ProcurementFundType fundType = requireFundType(id);
        if (fundType.getDescription() != null
                && requisitionLineRepository.existsByFundTypeIgnoreCaseAndDeletedFalse(fundType.getDescription())) {
            throw new InvalidRequestException("Fund type " + fundType.getDescription()
                    + " cannot be deleted because it is used by procurement requisition lines");
        }
        fundType.setDeleted(true);
        fundType.setActive(false);
        fundTypeRepository.save(fundType);
    }

    private ProcurementItemUnit requireItemUnit(Long id) {
        ProcurementItemUnit itemUnit = itemUnitRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Item unit not found with id: " + id));
        if (itemUnit.isDeleted()) {
            throw new RecordNotFoundException("Item unit not found with id: " + id);
        }
        return itemUnit;
    }

    private ProcurementFundType requireFundType(Long id) {
        ProcurementFundType fundType = fundTypeRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Fund type not found with id: " + id));
        if (fundType.isDeleted()) {
            throw new RecordNotFoundException("Fund type not found with id: " + id);
        }
        return fundType;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String requiredText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(field + " is required");
        }
        return value.trim();
    }
}
