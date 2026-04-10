package com.forecast.client;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
public class GoogleWeatherClient implements WeatherDataClient {

    @Qualifier("googleWeatherRestClient")
    private final RestClient restClient;

    @Override
    public String getProviderName() {
        return "google";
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
                .uri(uriBuilder -> uriBuilder.path("/currentConditions:lookup")
                        .queryParam("key", "{apiKey}")
                        .queryParam("location.latitude", lat.toString())
                        .queryParam("location.longitude", lon.toString())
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
        JsonNode temperatureNode = jsonNode.get("temperature");

        if (temperatureNode == null || !temperatureNode.has("degrees")) {
            throw new Exception("failed to decode response: missing temperature degrees data");
        }

        return new BigDecimal(temperatureNode.get("degrees").asText());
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
                .uri(uriBuilder -> uriBuilder.path("/forecast/days:lookup")
                        .queryParam("key", "{apiKey}")
                        .queryParam("location.latitude", lat)
                        .queryParam("location.latitude", lat)
                        .queryParam("days", days)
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
        JsonNode forecastList = jsonNode.get("forecastDays");

        var forecast = new ArrayList<Forecast>();

        try {
            for (var item : forecastList) {
                var dateTime = LocalDateTime.parse(item.get("interval").get("startTime").asText(),
                        DateTimeFormatter.ISO_DATE_TIME);
                var min = item.get("minTemperature").get("degrees").asDouble();
                var max = item.get("maxTemperature").get("degrees").asDouble();
                var windSpeed = item.get("daytimeForecast").get("wind").get("speed").get("value").asDouble();
                var humidity = item.get("daytimeForecast").get("relativeHumidity").asDouble();
                forecast.add(new Forecast(dateTime, min, max, windSpeed, humidity));
            }
        } catch (Exception e) {
            throw new Exception("failed to decode response: missing forecast data in body");
        }

        return forecast;
    }
}
