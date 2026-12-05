package com.mesatech.solicitudesservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.mesatech")
@AutoConfigurationPackage(basePackages = "com.mesatech")
@EnableJpaRepositories(basePackages = "com.mesatech")
public class SolicitudesServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(SolicitudesServiceApplication.class, args);
	}
}
