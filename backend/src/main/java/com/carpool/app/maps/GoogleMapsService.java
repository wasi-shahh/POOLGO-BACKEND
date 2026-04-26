package com.carpool.app.maps;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class GoogleMapsService {

  @Value("${app.maps.google-api-key:}")
  private String apiKey;

  private final RestTemplate restTemplate;

  public String rawDistanceMatrix(double oLat, double oLng, double dLat, double dLng) {
    if (apiKey == null || apiKey.isBlank()) {
      return "{\"warning\":\"No API key configured\"}";
    }
    String url = "https://maps.googleapis.com/maps/api/distancematrix/json?origins="
      + oLat + "," + oLng + "&destinations=" + dLat + "," + dLng + "&key=" + apiKey;
    ResponseEntity<String> res = restTemplate.getForEntity(url, String.class);
    return res.getBody();
  }
}