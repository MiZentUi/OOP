package com.forecast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.forecast.client.WeatherDataClient;
import com.forecast.service.WeatherService;

@SpringBootTest
public class WeatherServiceTests {

    @MockitoBean
    private WeatherDataClient client;

    @Autowired
    private WeatherService service;

    @Test
    void getCurrentWeather_validInput_returnCurrentWeather() throws Exception {
        var temp = new BigDecimal(15);
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(client.getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(temp);

        assertEquals(temp, service.getCurrentWeather(lat, lon).getTemperature());
        verify(client, times(1)).getCurrentWeather(any(), any());
    }

    @Test
    void getCurrentWeather_nullCoordinates_returnNullCurrentWeather() throws Exception {
        when(client.getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(null);

        assertEquals(null, service.getCurrentWeather(null, null).getTemperature());
        verify(client, times(1)).getCurrentWeather(any(), any());
    }

    @Test
    void getCurrentWeather_latitudeOverflow_returnNullCurrentWeather() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);

        when(client.getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException());

        assertEquals(null, service.getCurrentWeather(lat, lon));
        verify(client, times(1)).getCurrentWeather(any(), any());
    }
}
