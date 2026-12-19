package com.belentani.platform.config;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a -> a.requestMatchers(HttpMethod.GET, "/", "/index.html", "/styles.css", "/app.js", "/api/v1/catalog", "/api/v1/education", "/education.js", "/api/v1/media-budget/pcm", "/api/v1/media-budget/texture", "/api/v1/media-budget/render", "/api/v1/media-budget/texture-compressed", "/actuator/health").permitAll().anyRequest().denyAll()).build();
 }
}
