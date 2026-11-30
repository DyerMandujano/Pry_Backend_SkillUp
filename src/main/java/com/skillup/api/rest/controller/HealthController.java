package com.skillup.api.rest.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint liviano de salud para sondas de plataforma (Render HEAD/GET /) y monitoreo.
 */
@RestController
public class HealthController {

    /**
     * Endpoint REST: health.
     * @return resultado de tipo {@code ResponseEntity<Map<String, String>>} producido por la operación.
     */
    @RequestMapping(value = {"/", "/health"}, method = {RequestMethod.GET, RequestMethod.HEAD})
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "service", "SkillUp API"
        ));
    }
}
