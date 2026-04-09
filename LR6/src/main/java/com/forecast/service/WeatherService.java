package com.forecast.service;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.forecast.client.WeatherDataClient;
import com.forecast.model.CurrentWeather;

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
}
