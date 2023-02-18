package com.edupack.usermanager;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@ComponentScan(basePackages = "com.edupack.usermanager")
@EnableJpaRepositories(basePackages = "com.edupack.usermanager")
@EntityScan(basePackages = "com.edupack.usermanager")
@EnableAsync
public class BasicUserManagementConfiguration {
}
