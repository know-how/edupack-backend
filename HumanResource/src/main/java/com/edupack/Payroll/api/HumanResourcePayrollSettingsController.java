package com.edupack.Payroll.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Payroll.context.Models.HumanResourcePayrollSetting;
import com.edupack.Payroll.context.services.HumanResourcePayrollSettingService;
import com.edupack.Payroll.context.services.commands.CreatePayrollSetting;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.api
 * @Date 28/09/2023
 */
@RestController
@Api(tags = "Human Resource Payroll")
@RequestMapping("/v1/hr/payroll")
public class HumanResourcePayrollSettingsController {
    private final HumanResourcePayrollSettingService humanResourcePayrollSettingService;

    public HumanResourcePayrollSettingsController(HumanResourcePayrollSettingService humanResourcePayrollSettingService) {
        this.humanResourcePayrollSettingService = humanResourcePayrollSettingService;
    }

    @PostMapping("/create-settings")
    @ApiOperation("Create Payroll Setting")
    public HumanResourcePayrollSetting createSetting(@RequestBody CreatePayrollSetting createPayrollSetting){
        return humanResourcePayrollSettingService.create(createPayrollSetting);
    }

    @PutMapping("/update-setting/{settingId}")
    @ApiOperation("Update Payroll Setting")
    public HumanResourcePayrollSetting updateSetting(@RequestBody CreatePayrollSetting updatePayrollSettings, @PathVariable long settingId){
        updatePayrollSettings.setId(settingId);
        return humanResourcePayrollSettingService.create(updatePayrollSettings);
    }

    @GetMapping("/all-payroll-setting")
    @ApiOperation("Get all Payroll Settings")
    public Collection<HumanResourcePayrollSetting> getAllSetting(){
        return humanResourcePayrollSettingService.findAll();
    }

    @DeleteMapping("/delete-setting/{settingId}")
    @ApiOperation("Permanently Delete Settings")
    public HumanResourceDepartment delete(@PathVariable long settingId) {
        humanResourcePayrollSettingService.delete(settingId);
        return null;
    }

    @DeleteMapping("/soft-delete-department/{settingId}")
    @ApiOperation("Delete Setting")
    public HumanResourcePayrollSetting softDelete(@PathVariable long settingId) {
        humanResourcePayrollSettingService.pseudoDelete(settingId);
        return null;
    }
}
