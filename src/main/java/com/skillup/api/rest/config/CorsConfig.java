package com.skillup.api.rest.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Componente de configuración transversal y seguridad para Cors Config.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private static final String DEFAULT_ALLOWED_ORIGINS =
            "http://localhost:4200,https://localhost:4200,http://127.0.0.1:4200,https://127.0.0.1:4200,https://proyecto-front-end-skill-up-two.vercel.app";

    /** Referencia configurada para allowed origins raw. */
    @Value("${app.security.cors.allowed-origins:" + DEFAULT_ALLOWED_ORIGINS + "}")
    private String allowedOriginsRaw = DEFAULT_ALLOWED_ORIGINS;

    /**
     * Obtiene exact allowed origins.
     * @return resultado de tipo {@code List<String>} producido por la operación.
     */
    private List<String> getExactAllowedOrigins() {
        String raw = (allowedOriginsRaw != null && !allowedOriginsRaw.isBlank())
                ? allowedOriginsRaw
                : DEFAULT_ALLOWED_ORIGINS;
        List<String> origins = Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !s.contains("*"))
                .toList();
        return origins.isEmpty()
                ? List.of("https://proyecto-front-end-skill-up-two.vercel.app")
                : origins;
    }

    /**
     * Add cors mappings.
     * @param registry parámetro de entrada (registry).
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        List<String> origins = getExactAllowedOrigins();
        registry.addMapping("/**")
                .allowedOrigins(origins.toArray(String[]::new))
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Retry-After")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * Cors filter registration.
     * @return resultado de tipo {@code FilterRegistrationBean<CorsFilter>} producido por la operación.
     */
    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterRegistration() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(getExactAllowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Retry-After"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return bean;
    }
}
