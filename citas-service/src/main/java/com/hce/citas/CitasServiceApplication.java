package com.hce.citas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class CitasServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CitasServiceApplication.class, args);
    }
}
