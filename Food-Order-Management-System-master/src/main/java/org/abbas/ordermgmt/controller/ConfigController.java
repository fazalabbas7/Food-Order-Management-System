package org.abbas.ordermgmt.controller;

import org.abbas.ordermgmt.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@CrossOrigin(origins = "*")
public class ConfigController {

    @Value("${google.maps.api-key}")
    private String googleMapsApiKey;

    @GetMapping("/google-maps-key")
    public ResponseEntity<ApiResponse<Map<String, String>>> getGoogleMapsApiKey() {
        Map<String, String> config = new HashMap<>();
        config.put("apiKey", googleMapsApiKey);
        return ResponseEntity.ok(ApiResponse.success(config));
    }
}
