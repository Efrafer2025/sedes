package com.vetnova.sedes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sedesOpenApi() {
        return new OpenAPI().info(new Info()
                .title("VetNova - API Sedes")
                .description("CRUD logico de sedes y validacion de ubicaciones geograficas.")
                .version("1.0.0"));
    }
}
