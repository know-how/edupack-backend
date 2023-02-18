package com.edupack;

import com.edupack.usermanager.BasicUserManagementAware;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@BasicUserManagementAware
@EnableFeignClients
//@EnablePesepayIntegration
@EnableJpaRepositories(basePackages = {"com.edupack"})
@EntityScan
public class EdupackApplication {
	public static void main(String[] args) {
		SpringApplication.run(EdupackApplication.class, args);
	}

}
