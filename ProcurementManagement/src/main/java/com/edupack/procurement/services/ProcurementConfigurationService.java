package com.edupack.procurement.services;

import com.edupack.procurement.Model.ProcurementConfiguration;
import com.edupack.procurement.Model.ProcurementFundType;
import com.edupack.procurement.Model.ProcurementItemUnit;
import com.edupack.procurement.services.commands.CreateFundTypeCommand;
import com.edupack.procurement.services.commands.CreateItemUnitCommand;
import com.edupack.procurement.services.commands.UpdateFundTypeCommand;
import com.edupack.procurement.services.commands.UpdateItemUnitCommand;
import com.edupack.procurement.services.commands.UpdateProcurementConfigurationCommand;

import java.util.List;

public interface ProcurementConfigurationService {

    ProcurementConfiguration getConfiguration();

    ProcurementConfiguration updateConfiguration(UpdateProcurementConfigurationCommand command);

    List<ProcurementItemUnit> listItemUnits();

    ProcurementItemUnit createItemUnit(CreateItemUnitCommand command);

    ProcurementItemUnit updateItemUnit(Long id, UpdateItemUnitCommand command);

    void deleteItemUnit(Long id);

    List<ProcurementFundType> listFundTypes();

    ProcurementFundType createFundType(CreateFundTypeCommand command);

    ProcurementFundType updateFundType(Long id, UpdateFundTypeCommand command);

    void deleteFundType(Long id);
}
