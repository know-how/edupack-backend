package com.edupack.notifications.sms.charges.api;

import com.edupack.notifications.sms.charges.context.SMSCharge;
import com.edupack.notifications.sms.charges.context.SMSChargeCommand;
import com.edupack.notifications.sms.charges.context.SMSChargeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */


@RestController
@Api(tags = "SMS Charges")
public class SMSChargeRestController {

    private final SMSChargeService smsChargeService;

    public SMSChargeRestController(SMSChargeService smsChargeService) {
        this.smsChargeService = smsChargeService;
    }

    @PostMapping("/v1/sms-charges")
    @ApiOperation("Create")
    public SMSCharge create(@RequestBody SMSChargeCommand command){
        return smsChargeService.create(command);
    }

    @PutMapping("/v1/sms-charges/{smsChargeId}")
    @ApiOperation("Update")
    public SMSCharge create(@RequestBody SMSChargeCommand command,
                            @PathVariable("smsChargeId") long smsChargeId){
        command.setId(smsChargeId);
        return smsChargeService.create(command);
    }

    @GetMapping("/v1/sms-charges")
    @ApiOperation("Get SMS Charges")
    public Collection<SMSCharge> findAll(){
        return smsChargeService.findAll();
    }

    @GetMapping("/v1/sms-charges/by-currency-code")
    @ApiOperation("Get SMS Charge by currency code")
    public SMSCharge findAllByCurrencyCode(@RequestParam String currencyCode){
        return smsChargeService.findByCurrencyCode(currencyCode);
    }

}
