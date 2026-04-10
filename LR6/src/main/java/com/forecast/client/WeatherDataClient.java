package com.forecast.client;

import java.math.BigDecimal;
import java.util.List;

import com.forecast.model.Forecast;

public interface WeatherDataClient {
    String getProviderName();

    BigDecimal getCurrentWeather(BigDecimal lat, BigDecimal lon) throws Exception;

    List<Forecast> getForecast(BigDecimal lat, BigDecimal lon, int days) throws Exception;
}
