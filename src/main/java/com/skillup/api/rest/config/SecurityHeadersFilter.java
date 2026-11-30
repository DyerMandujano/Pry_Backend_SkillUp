package com.skillup.api.rest.config;

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro de Seguridad HTTP y Capa de Transporte (OWASP ASVS V9 y V14)
 * Inyecta cabeceras defensivas para garantizar HTTPS estricto y mitigar ataques de degradación.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class SecurityHeadersFilter implements Filter {

    private static final String DEFAULT_ALLOWED_ORIGINS =
            "http://localhost:4200,https://localhost:4200,http://127.0.0.1:4200,https://127.0.0.1:4200,https://proyecto-front-end-skill-up-two.vercel.app";

    /** Referencia configurada para allowed origins raw. */
    @Value("${app.security.cors.allowed-origins:" + DEFAULT_ALLOWED_ORIGINS + "}")
    private String allowedOriginsRaw = DEFAULT_ALLOWED_ORIGINS;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (response instanceof HttpServletResponse httpServletResponse) {
            // 1. Forzar HTTPS estricto (HSTS - HTTP Strict Transport Security)
            httpServletResponse.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload");

            // 2. Prevenir ataque de sniffing de tipo MIME (CWE-79 / CWE-116)
            httpServletResponse.setHeader("X-Content-Type-Options", "nosniff");

            // 3. Mitigación de Clickjacking (CWE-1021), permitiendo visor PDF público de materiales en orígenes autorizados
            String path = extractNormalizedPath(request);
            boolean esPdfPublico = path.startsWith("/uploads/")
                    && !path.startsWith("/uploads/pago_")
                    && !path.matches("^/uploads/[a-f0-9]{8}_pago_.+")
                    && path.endsWith(".pdf");

            if (esPdfPublico) {
                httpServletResponse.setHeader("Content-Security-Policy",
                        "frame-ancestors 'self' " + buildFrameAncestorsOrigins());
            } else {
                httpServletResponse.setHeader("X-Frame-Options", "SAMEORIGIN");
                httpServletResponse.setHeader("Content-Security-Policy", "frame-ancestors 'self'");
            }

            // 4. Política de referencia segura para no fugar rutas sensibles en encabezados Referer
            httpServletResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

            // 5. Permisos de características del navegador restringidas
            httpServletResponse.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
        }

        chain.doFilter(request, response);
    }

    /**
     * Extract normalized path.
     * @param request parámetro de entrada (request).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String extractNormalizedPath(ServletRequest request) {
        if (!(request instanceof HttpServletRequest httpReq) || httpReq.getRequestURI() == null) {
            return "";
        }
        String uri = httpReq.getRequestURI();
        String ctx = httpReq.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx)) {
            uri = uri.substring(ctx.length());
        }
        return uri.toLowerCase(Locale.ROOT);
    }

    /**
     * Build frame ancestors origins.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String buildFrameAncestorsOrigins() {
        String raw = (allowedOriginsRaw != null && !allowedOriginsRaw.isBlank())
                ? allowedOriginsRaw
                : DEFAULT_ALLOWED_ORIGINS;
        String joined = Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !s.contains("*"))
                .collect(Collectors.joining(" "));
        return joined.isEmpty() ? "https://proyecto-front-end-skill-up-two.vercel.app" : joined;
    }
}
