package com.jimas13.basket.api.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI basketOpenApi() {

        return new OpenAPI()
                .info(new Info()
                        .title("Basket API")
                        .version("1.0.0")
                        .description("""
                    REST API for managing products and shopping baskets.
                    Supports product management and basket operations.
                    """)
                        .contact(new Contact()
                                .name("Basket API Team")
                        )
                );
    }
}