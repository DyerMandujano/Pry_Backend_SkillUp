package com.skillup.api.rest.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * La ruta /uploads/{fileName} ahora es servida de forma persistente desde Azure SQL
 * (con fallback local) a través de FileUploadController.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
}
