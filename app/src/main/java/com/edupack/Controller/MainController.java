package com.edupack.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Controller
 * @Date 4/11/2022
 */

@RestController
public class MainController {
    /* Created by knowhow on 4/11/2022 */

    @GetMapping("/")
    public String viewHomePage(Model model) {
//        String appName = SettingsMain.getAppName();

//        model.addAttribute("appName", appName);

        return ("<h1>Welcom</h1>");
    }
}
 