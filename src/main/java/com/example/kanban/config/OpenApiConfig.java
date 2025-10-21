package com.example.kanban.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Kanban API")
                        .version("0.0.1")
                        .description("API para gestionar un tablero Kanban (proyectos, tareas, comentarios, usuarios)")
                        .contact(new Contact().name("Kanban Dev Team").email("dev@example.com"))
                );
    }
}

