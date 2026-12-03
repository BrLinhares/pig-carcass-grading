package com.brlinhares.carcassgrading;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CarcassGradingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarcassGradingApplication.class, args);
    }
}
