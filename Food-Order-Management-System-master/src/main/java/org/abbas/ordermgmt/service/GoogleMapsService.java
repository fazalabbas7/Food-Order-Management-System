package org.abbas.ordermgmt.service;

import com.google.maps.GeoApiContext;
import com.google.maps.GeocodingApi;
import com.google.maps.model.GeocodingResult;
import com.google.maps.errors.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;

@Service
public class GoogleMapsService {

    @Value("${google.maps.api-key}")
    private String apiKey;

    private GeoApiContext geoApiContext;

    @PostConstruct
    public void init() {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            this.geoApiContext = new GeoApiContext.Builder()
                    .apiKey(apiKey)
                    .build();
        } else {
            System.err.println("Google Maps API Key is not configured. Geocoding functionality will be disabled.");
        }
    }

    public GeocodingResult geocodeAddress(String address) throws InterruptedException, ApiException, IOException {
        if (geoApiContext == null) {
            System.err.println("Google Maps API Context not initialized. Cannot perform geocoding.");
            return null;
        }
        
        GeocodingResult[] results = GeocodingApi.geocode(geoApiContext, address).await();
        if (results != null && results.length > 0) {
            return results[0];
        }
        return null;
    }

    // You can add other Google Maps API methods here as needed, e.g., for distance matrix, reverse geocoding, etc.
}
