package com.kerwyn.xmlvalidator.api;

import com.kerwyn.xmlvalidator.core.ValidationService;
import com.kerwyn.xmlvalidator.core.XsdValidationService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ValidatorApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ValidatorApiApplication.class, args);
    }

    @Bean
    public ValidationService validationService() {
        return new XsdValidationService();
    }
}
