package com.edupack.procurement.services;

import com.edupack.procurement.Model.ProcurementEgpSubmission;
import com.edupack.procurement.Model.ProcurementRfqHeader;
import com.edupack.procurement.services.commands.EgpSettingsCommand;
import com.edupack.procurement.services.dto.EgpSettingsView;

import java.util.List;

public interface ProcurementEgpService {

    EgpSettingsView getSettings();

    EgpSettingsView updateSettings(EgpSettingsCommand command);

    ProcurementRfqHeader pushToEgp(Long rfqId);

    List<ProcurementEgpSubmission> submissions(Long rfqId);
}
