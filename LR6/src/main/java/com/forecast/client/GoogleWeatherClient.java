package com.forecast.client;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

@Component
public class GoogleWeatherClient implements WeatherDataClient {

    @Override
    public BigDecimal getCurrentWeather(BigDecimal lat, BigDecimal lon) throws Exception {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCurrentWeather'");
    }
}
