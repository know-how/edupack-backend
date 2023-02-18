package com.edupack.notifications.sms.domain.api;

import com.edupack.notifications.sms.domain.context.SentSMSService;
import com.edupack.notifications.sms.domain.context.SentSMS;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "SMSes")
@RequestMapping("/v1/sms")
public class SentSmsRestController {

    private final SentSMSService readSMSService;

    public SentSmsRestController(SentSMSService readSMSService) {
        this.readSMSService = readSMSService;
    }

    @ApiOperation("Get Paginated Sms Account Integration Credentials")
    @GetMapping
    public Page<SentSMS> getPaginatedSmsAccountIntegrationCredentials(
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(value = "search", required = false) String search) {
        return readSMSService.findAll(pageable, search);
    }

}
