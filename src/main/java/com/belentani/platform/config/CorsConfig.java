package com.belentani.platform.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowCredentials(true);
        config.setAllowedOrigins(List.of(
            "http://localhost:3000",
            "http://localhost:8080",
            "https://belentani.es",
            "https://www.belentani.es",
            "https://belentani.com",
            "https://www.belentani.com",
            "https://judas.belentani.com",
            "https://manosabiertas.belentani.com"
        ));
        config.setAllowedHeaders(List.of(
            "Origin",
            "Content-Type",
            "Accept",
            "Authorization",
            "X-Requested-With",
            "Access-Control-Request-Method",
            "Access-Control-Request-Headers"
        ));
        config.setAllowedMethods(List.of(
            "GET",
            "POST",
            "PUT",
            "DELETE",
            "OPTIONS",
            "PATCH"
        ));
        config.setMaxAge(3600L);

        source.registerCorsConfiguration("/api/v1/education", new CorsConfiguration());
        source.registerCorsConfiguration("/api/**", config);
        return new CorsFilter(source);
    }
}
