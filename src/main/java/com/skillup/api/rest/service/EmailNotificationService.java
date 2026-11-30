package com.skillup.api.rest.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Envío de correos transaccionales vía API HTTPS (Brevo o Resend) usando Java 21 HttpClient
 * sin dependencias externas adicionales.
 */
@Service
public class EmailNotificationService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);
    /** Referencia configurada para object mapper. */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    /** Referencia configurada para brevo endpoint. */
    private static final URI BREVO_ENDPOINT = URI.create("https://api.brevo.com/v3/smtp/email");
    /** Referencia configurada para resend endpoint. */
    private static final URI RESEND_ENDPOINT = URI.create("https://api.resend.com/emails");

    /** Referencia configurada para provider. */
    @Value("${app.security.mail.provider:brevo}")
    private String provider = "brevo";

    /** Referencia configurada para api key. */
    @Value("${app.security.mail.api-key:}")
    private String apiKey = "";

    /** Referencia configurada para from email. */
    @Value("${app.security.mail.from-email:}")
    private String fromEmail = "";

    /** Referencia configurada para from name. */
    @Value("${app.security.mail.from-name:SkillUp Soporte}")
    private String fromName = "SkillUp Soporte";

    /** Referencia configurada para logo url. */
    @Value("${app.security.mail.logo-url:https://proyecto-front-end-skill-up-two.vercel.app/img/logo-skillup.png}")
    private String logoUrl = "https://proyecto-front-end-skill-up-two.vercel.app/img/logo-skillup.png";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    /**
     * Asigna provider.
     * @param provider parámetro de entrada (provider).
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Asigna api key.
     * @param apiKey parámetro de entrada (api key).
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Asigna from email.
     * @param fromEmail parámetro de entrada (from email).
     */
    public void setFromEmail(String fromEmail) {
        this.fromEmail = fromEmail;
    }

    /**
     * Asigna from name.
     * @param fromName parámetro de entrada (from name).
     */
    public void setFromName(String fromName) {
        this.fromName = fromName;
    }

    /**
     * Verifica si configured.
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank()
                && fromEmail != null && !fromEmail.isBlank();
    }

    /**
     * Envía codigo recuperacion.
     * @param destino parámetro de entrada (destino).
     * @param codigoOtp parámetro de entrada (codigo otp).
     * @param minutosValidez parámetro de entrada (minutos validez).
     */
    public void enviarCodigoRecuperacion(String destino, String codigoOtp, int minutosValidez) {
        if (!isConfigured()) {
            /**
             * Illegal state exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalStateException("El servicio de correo no está configurado en el servidor.");
        }
        if (destino == null || destino.isBlank() || codigoOtp == null || codigoOtp.isBlank()) {
            /**
             * Illegal argument exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalArgumentException("Destino y código OTP son obligatorios.");
        }

        String asunto = "SkillUp - Código de verificación para restablecer tu contraseña";
        String textoPlano = String.format(
                "Hola,\n\nTu código de verificación para restablecer tu contraseña en SkillUp es: %s\n\n"
                        + "Este código vence en %d minutos y es de un solo uso.\n"
                        + "Si no solicitaste este cambio, ignora este mensaje.\n\nSkillUp Soporte",
                codigoOtp, minutosValidez
        );
        String logoBlock = (logoUrl != null && !logoUrl.isBlank())
                ? "<div style=\"text-align:center;margin-bottom:20px;padding-bottom:16px;border-bottom:1px solid #1e293b;\">"
                + "<img src=\"" + logoUrl.trim() + "\" alt=\"SkillUp\" width=\"64\" style=\"display:inline-block;width:64px;height:auto;vertical-align:middle;border:0;\" />"
                + "<div style=\"margin-top:8px;font-size:20px;font-weight:800;letter-spacing:0.5px;color:#ffffff;\">Skill<span style=\"color:#38bdf8;\">Up</span></div>"
                + "</div>"
                : "";
        String html = "<div style=\"font-family:Segoe UI,Arial,sans-serif;max-width:520px;margin:0 auto;padding:28px 24px;background:#0f172a;color:#e2e8f0;border-radius:12px;\">"
                + logoBlock
                + "<h2 style=\"color:#38bdf8;margin-top:0;text-align:center;font-size:20px;\">Recuperación de contraseña</h2>"
                + "<p style=\"line-height:1.5;\">Recibimos una solicitud para restablecer tu contraseña de acceso. Usa el siguiente código de un solo uso:</p>"
                + "<div style=\"text-align:center;margin:24px 0;\">"
                + "<span style=\"display:inline-block;padding:14px 28px;font-size:28px;font-weight:700;letter-spacing:6px;background:#1e293b;color:#ffffff;border:1px solid #38bdf8;border-radius:8px;\">"
                + codigoOtp
                + "</span></div>"
                + "<p style=\"color:#94a3b8;font-size:14px;line-height:1.5;\">Este código vence en <strong>" + minutosValidez + " minutos</strong>. "
                + "No lo compartas con nadie. Si no realizaste esta solicitud, puedes ignorar este correo.</p>"
                + "</div>";

        try {
            String prov = provider != null ? provider.trim().toLowerCase(Locale.ROOT) : "brevo";
            HttpRequest.Builder reqBuilder;
            String payload;

            if ("resend".equals(prov)) {
                String remitente = (fromName != null && !fromName.isBlank())
                        ? fromName.trim() + " <" + fromEmail.trim() + ">"
                        : fromEmail.trim();
                payload = OBJECT_MAPPER.writeValueAsString(Map.of(
                        "from", remitente,
                        "to", List.of(destino.trim()),
                        "subject", asunto,
                        "text", textoPlano,
                        "html", html
                ));
                reqBuilder = HttpRequest.newBuilder()
                        .uri(RESEND_ENDPOINT)
                        .header("Authorization", "Bearer " + apiKey.trim());
            } else {
                String senderName = (fromName != null && !fromName.isBlank()) ? fromName.trim() : "SkillUp Soporte";
                payload = OBJECT_MAPPER.writeValueAsString(Map.of(
                        "sender", Map.of("name", senderName, "email", fromEmail.trim()),
                        "to", List.of(Map.of("email", destino.trim())),
                        "subject", asunto,
                        "textContent", textoPlano,
                        "htmlContent", html
                ));
                reqBuilder = HttpRequest.newBuilder()
                        .uri(BREVO_ENDPOINT)
                        .header("api-key", apiKey.trim());
            }

            HttpRequest request = reqBuilder
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.error("Error al enviar correo OTP mediante proveedor={} status={}", prov, response.statusCode());
                /**
                 * Runtime exception.
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException("No se pudo enviar el correo de verificación en este momento.");
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Fallo de comunicación al enviar correo OTP: {}", e.getMessage());
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("No se pudo enviar el correo de verificación en este momento.");
        }
    }
}
