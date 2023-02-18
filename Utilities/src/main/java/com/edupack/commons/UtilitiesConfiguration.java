package com.edupack.commons;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.commons
 * @Date 7/11/2022
 */

@Configuration
@ComponentScan(basePackages = "com.edupack.commons")
@EnableJpaAuditing
public class UtilitiesConfiguration {
    /* Created by knowhow on 7/11/2022 */
}
 