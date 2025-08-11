package com.dico.project.projectservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Aplica la configuración a todos los endpoints
                .allowedOrigins("http://localhost:5173") // Permite solicitudes desde tu app de Vue
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Permite los métodos que necesitas
                .allowedHeaders("*") // Permite todos los headers
                .allowCredentials(true); // Permite el envío de cookies y tokens de autenticación
    }
}