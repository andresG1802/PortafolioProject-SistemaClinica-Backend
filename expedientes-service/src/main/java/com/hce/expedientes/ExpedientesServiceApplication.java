package com.hce.expedientes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ExpedientesServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpedientesServiceApplication.class, args);
    }
}
