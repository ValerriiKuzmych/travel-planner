package io.github.valeriikuzmych.travelplanner.service.weather;

import io.github.valeriikuzmych.travelplanner.exception.WeatherUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class WeatherServiceImpl implements WeatherService {

    @Value("${weather.api.key}")
    private String apiKey;
    @Value("${weather.forecast.url}")
    private String forecastUrl;
    @Value("${weather.geo.url}")
    private String geoUrl;


    private final RestTemplate restTemplate;

    public WeatherServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Map<String, Object> getWeather(String city) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new WeatherUnavailableException("Weather API key is not configured");
        }

        try {
            String geoRequest = String.format("%s?q=%s&limit=1&appid=%s", geoUrl, city, apiKey);

            ResponseEntity<List> geoResponse = restTemplate.getForEntity(geoRequest, List.class);

            if (geoResponse.getBody() == null || geoResponse.getBody().isEmpty()) {
                throw new WeatherUnavailableException("City not found: " + city);
            }

            Map<String, Object> location = (Map<String, Object>) geoResponse.getBody().get(0);

            Number lat = (Number) location.get("lat");
            Number lon = (Number) location.get("lon");

            String forecastRequest = String.format("%s?lat=%s&lon=%s&appid=%s&units=metric",
                    forecastUrl, lat, lon, apiKey);

            ResponseEntity<Map> forecastResponse = restTemplate.getForEntity(forecastRequest, Map.class);

            if (forecastResponse.getBody() == null) {
                throw new WeatherUnavailableException("Empty forecast for " + city);
            }

            return forecastResponse.getBody();

        } catch (RestClientException ex) {
            throw new WeatherUnavailableException("Weather request failed for " + city, ex);
        }
    }

}
