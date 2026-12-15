package com.edupack.procurement.api;

import com.edupack.procurement.Model.ProcurementEgpSubmission;
import com.edupack.procurement.Model.ProcurementRfqHeader;
import com.edupack.procurement.services.ProcurementEgpService;
import com.edupack.procurement.services.commands.EgpSettingsCommand;
import com.edupack.procurement.services.dto.EgpSettingsView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Procurement eGP")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementEgpController {

    private final ProcurementEgpService egpService;

    @GetMapping("/egp/settings")
    @Operation(summary = "Get eGP Zimbabwe integration settings")
    public EgpSettingsView getSettings() {
        return egpService.getSettings();
    }

    @PutMapping("/egp/settings")
    @Operation(summary = "Update eGP Zimbabwe integration settings")
    public EgpSettingsView updateSettings(@RequestBody EgpSettingsCommand command) {
        return egpService.updateSettings(command);
    }

    @PostMapping("/rfqs/{id}/push-to-egp")
    @Operation(summary = "Push an approved RFQ to the eGP Zimbabwe portal")
    public ProcurementRfqHeader pushToEgp(@PathVariable Long id) {
        return egpService.pushToEgp(id);
    }

    @GetMapping("/rfqs/{id}/egp-submissions")
    @Operation(summary = "List eGP submission attempts for an RFQ")
    public List<ProcurementEgpSubmission> submissions(@PathVariable Long id) {
        return egpService.submissions(id);
    }
}
