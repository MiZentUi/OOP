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

    private record Coords(BigDecimal lat, BigDecimal lon) {
    }

    private final Map<String, Coords> cities = Map.of(
            "minsk", new Coords(new BigDecimal("53.9006"), new BigDecimal("27.5590")),
            "london", new Coords(new BigDecimal("51.5072"), new BigDecimal("0.1276")),
            "tokyo", new Coords(new BigDecimal("35.6764"), new BigDecimal("139.6500")),
            "shanghai", new Coords(new BigDecimal("31.2304"), new BigDecimal("121.4737")),
            "warsaw", new Coords(new BigDecimal("52.2297"), new BigDecimal("21.0122")));

    public CurrentWeather getCurrentWeather(BigDecimal lat, BigDecimal lon, String providerName) {
        try {
            BigDecimal temperature = clients.get(providerName).getCurrentWeather(lat, lon);
            return new CurrentWeather(temperature);
        } catch (Exception e) {
            return null;
        }
    }

    public CurrentWeather getCurrentWeatherByCity(String cityName, String providerName) {
        if (!cities.containsKey(cityName.toLowerCase())) {
            throw new RuntimeException("city not supported");
        }

        var city = cities.get(cityName.toLowerCase());
        return getCurrentWeather(city.lat(), city.lon(), providerName);
    }

    public List<Forecast> getForecast(BigDecimal lat, BigDecimal lon, int days, String providerName) {
        try {
            return clients.get(providerName).getForecast(lat, lon, days);
        } catch (Exception e) {
            return null;
        }
    }

    public List<Forecast> getForecastByCity(String cityName, int days, String providerName) {
        if (!cities.containsKey(cityName.toLowerCase())) {
            throw new RuntimeException("city not supported");
        }

        var city = cities.get(cityName.toLowerCase());
        return getForecast(city.lat(), city.lon(), days, providerName);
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

    public List<LocationTemperature> getTemperatureListByCity(List<String> cityNames, String providerName) {
        for (var city : cityNames) {
            if (!cities.containsKey(city.toLowerCase())) {
                throw new RuntimeException("city not supported");
            }
        }

        var cityList = cityNames.stream().map(c -> cities.get(c.toLowerCase())).toList();

        return getTemperatureList(cityList.stream().map(Coords::lat).toList(),
                cityList.stream().map(Coords::lon).toList(),
                providerName);
    }
}
