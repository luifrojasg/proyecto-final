package com.tienda.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

/** Permite que el frontend (otro dominio) llame al backend (RNF-03). */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${app.cors.origins:*}")
    private String origenes;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] lista = Arrays.stream(origenes.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .toArray(String[]::new);

        registry.addMapping("/api/**")
                .allowedOrigins(lista)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
