package com.forecast.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.forecast.client.WeatherDataClient;
import com.forecast.model.CurrentWeather;
import com.forecast.model.Forecast;
import com.forecast.model.LocationTemperature;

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

    public List<LocationTemperature> getTemperatureList(List<BigDecimal> latitudeList, List<BigDecimal> longitudeList,
            String providerName) {
        if (latitudeList == null || longitudeList == null) {
            return null;
        }

        if (latitudeList.isEmpty() || longitudeList.isEmpty()) {
            throw new RuntimeException("coordinates list required at least one location");
        }

        try {
            var client = clients.get(providerName);
            var size = Math.min(latitudeList.size(), longitudeList.size());
            var temps = new ArrayList<LocationTemperature>();
            for (int i = 0; i < size; i++) {
                var lat = latitudeList.get(i);
                var lon = longitudeList.get(i);
                var temp = client.getCurrentWeather(lat, lon);
                temps.add(new LocationTemperature(lat, lon, temp));
            }
            return temps;
        } catch (Exception e) {
            return null;
        }
    }
}
