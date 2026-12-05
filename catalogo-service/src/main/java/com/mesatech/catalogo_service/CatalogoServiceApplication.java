package com.mesatech.catalogoservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.mesatech")
@AutoConfigurationPackage(basePackages = "com.mesatech")
@EnableJpaRepositories(basePackages = "com.mesatech")
public class CatalogoServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(CatalogoServiceApplication.class, args);
	}
}
