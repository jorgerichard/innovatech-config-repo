package com.innovatech.tareas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class TareasServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TareasServiceApplication.class, args);
    }
}
