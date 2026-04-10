package com.forecast.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.forecast.model.Forecast;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OpenWeatherClient implements WeatherDataClient {

    @Qualifier("openWeatherRestClient")
    private final RestClient restClient;

    @Override
    public String getProviderName() {
        return "openweather";
    }

    @Override
    public BigDecimal getCurrentWeather(BigDecimal lat, BigDecimal lon) throws Exception {
        if (lat == null || lon == null) {
            throw new Exception("coordinates must be not null");
        }

        if (lat.compareTo(new BigDecimal(-90)) < 0 || lat.compareTo(new BigDecimal(90)) > 0 ||
                lon.compareTo(new BigDecimal(-180)) < 0 || lon.compareTo(new BigDecimal(180)) > 0) {
            throw new Exception("coordinates must be in bounds (lat: -90..90, lon: -180..180)");
        }

        var response = restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/weather")
                        .queryParam("appid", "{apiKey}")
                        .queryParam("lat", lat.toString())
                        .queryParam("lon", lon.toString())
                        .queryParam("units", "metric")
                        .build())
                .retrieve()
                .toEntity(String.class);

        if (response.getStatusCode() != HttpStatus.OK) {
            throw new Exception("openweather returned bad status: " + response.getStatusCode());
        }

        if (response.getBody().isEmpty()) {
            throw new Exception("failed to decode response: missing json in body");
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(response.getBody());
        JsonNode mainNode = jsonNode.get("main");

        if (mainNode == null || !mainNode.has("temp")) {
            throw new Exception("failed to decode response: missing temperature data");
        }

        return new BigDecimal(mainNode.get("temp").asText());
    }

    @Override
    public List<Forecast> getForecast(BigDecimal lat, BigDecimal lon, int days) throws Exception {
        if (lat == null || lon == null) {
            throw new Exception("coordinates must be not null");
        }

        if (days < 1) {
            throw new Exception("days value must be positive");
        }

        if (lat.compareTo(new BigDecimal(-90)) < 0 || lat.compareTo(new BigDecimal(90)) > 0 ||
                lon.compareTo(new BigDecimal(-180)) < 0 || lon.compareTo(new BigDecimal(180)) > 0) {
            throw new Exception("coordinates must be in bounds (lat: -90..90, lon: -180..180)");
        }

        var response = restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/forecast")
                        .queryParam("appid", "{apiKey}")
                        .queryParam("lat", lat)
                        .queryParam("lon", lon)
                        .queryParam("days", days)
                        .queryParam("units", "metric")
                        .build())
                .retrieve()
                .toEntity(String.class);

        if (response.getStatusCode() != HttpStatus.OK) {
            throw new Exception("google weather returned bad status: " + response.getStatusCode());
        }

        if (response.getBody().isEmpty()) {
            throw new Exception("failed to decode response: missing json in body");
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(response.getBody());
        JsonNode forecastList = jsonNode.get("list");

        var forecast = new ArrayList<Forecast>();

        try {
            for (var item : forecastList) {
                var dateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(item.get("dt").asLong()), ZoneOffset.UTC);
                var min = item.get("main").get("temp_min").asDouble();
                var max = item.get("main").get("temp_max").asDouble();
                var windSpeed = item.get("wind").get("speed").asDouble();
                var humidity = item.get("main").get("humidity").asDouble();
                forecast.add(new Forecast(dateTime, min, max, windSpeed, humidity));
            }
        } catch (Exception e) {
            throw new Exception("failed to decode response: missing forecast data in body");
        }

        return forecast;
    }
}
