package com.example.CorporateTravelManagementSystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI corporateTravelOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Corporate Travel Management System API")
                        .description("Enterprise-grade Corporate Travel Itinerary & Approval Workflow System. " +
                                "Manages travel requests, multi-level approvals, itinerary booking, " +
                                "expense reconciliation, and budget tracking.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("HCL Technologies")
                                .email("travel-system@hcl.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://springdoc.org")));
    }
}
