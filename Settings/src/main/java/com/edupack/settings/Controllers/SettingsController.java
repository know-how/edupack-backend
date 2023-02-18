package com.edupack.settings.Controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.com.edupack.settings.Controllers
 * @Date 5/11/2022
 */
@RestController
@RequestMapping(value ="/system-settings")
public class SettingsController {
    /* Created by knowhow on 5/11/2022 */

    @GetMapping("/")
    public String home(){
        return "Hello settings";
    }
}
 