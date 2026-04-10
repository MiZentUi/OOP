package com.forecast.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.forecast.client.WeatherDataClient;
import com.forecast.model.CurrentWeather;
import com.forecast.model.Forecast;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WeatherService {

    @Qualifier("weatherClientsByProviderName")
    private final Map<String, WeatherDataClient> clients;

    public CurrentWeather getCurrentWeather(BigDecimal lat, BigDecimal lon, String providerName) {
        try {
            BigDecimal temperature = clients.get(providerName).getCurrentWeather(lat, lon);
            return new CurrentWeather(temperature);
        } catch (Exception e) {
            return null;
        }
    }

    public List<Forecast> getForecast(BigDecimal lat, BigDecimal lon, int days, String providerName) {
        try {
            return clients.get(providerName).getForecast(lat, lon, days);
        } catch (Exception e) {
            return null;
        }
    }
}
