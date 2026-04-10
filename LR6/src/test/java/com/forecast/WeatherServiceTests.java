package com.forecast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.forecast.client.GoogleWeatherClient;
import com.forecast.client.OpenWeatherClient;
import com.forecast.client.WeatherDataClient;
import com.forecast.model.Forecast;
import com.forecast.service.WeatherService;

@SpringBootTest
public class WeatherServiceTests {

    @MockitoBean(name = "weatherClientsByProviderName")
    private Map<String, WeatherDataClient> clients;

    @Autowired
    private WeatherService service;

    @BeforeEach
    void initClients() {
        var openweather = mock(OpenWeatherClient.class);
        var google = mock(GoogleWeatherClient.class);

        when(clients.get("openweather")).thenReturn(openweather);
        when(clients.get("google")).thenReturn(google);
    }

    @Test
    void getCurrentWeather_validInput_returnCurrentWeather() throws Exception {
        var temp = new BigDecimal(15);
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(temp);

        assertEquals(temp, service.getCurrentWeather(lat, lon, provider).getTemperature());
        verify(clients.get(provider), times(1)).getCurrentWeather(any(), any());
    }

    @Test
    void getCurrentWeather_nullCoordinates_returnNullCurrentWeather() throws Exception {
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(null);

        assertEquals(null, service.getCurrentWeather(null, null, provider).getTemperature());
        verify(clients.get(provider), times(1)).getCurrentWeather(any(), any());
    }

    @Test
    void getCurrentWeather_latitudeOverflow_returnNullCurrentWeather() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException());

        assertEquals(null, service.getCurrentWeather(lat, lon, provider));
        verify(clients.get(provider), times(1)).getCurrentWeather(any(), any());
    }

    @Test
    void getCurrentWeather_wrongProvider_returnNullCurrentWeather() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "__wrong_provider";

        if (clients.keySet().contains(provider)) {
            when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                    .thenThrow(new RuntimeException());
        }

        assertEquals(null, service.getCurrentWeather(lat, lon, provider));
    }

    @Test
    void getCurrentWeather_nullProvider_returnNullCurrentWeather() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException());

        assertEquals(null, service.getCurrentWeather(lat, lon, null));
    }

    @Test
    void getForecast_validInput_returnCurrentWeather() throws Exception {
        var forecast = List.of(
                new Forecast(LocalDateTime.of(2026, 4, 10, 12, 0), 10, 15, 10, 50),
                new Forecast(LocalDateTime.of(2026, 4, 12, 12, 0), 8, 12, 12, 55));
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getForecast(any(BigDecimal.class), any(BigDecimal.class), anyInt()))
                .thenReturn(forecast);

        assertEquals(forecast, service.getForecast(lat, lon, forecast.size(), provider));
        verify(clients.get(provider), times(1)).getForecast(any(), any(), anyInt());
    }

    @Test
    void getForecast_nullCoordinates_returnNullCurrentWeather() throws Exception {
        var provider = "openweather";

        when(clients.get(provider).getForecast(isNull(), isNull(), anyInt()))
                .thenThrow(Exception.class);

        assertNull(service.getForecast(null, null, 2, provider));
        verify(clients.get(provider), times(1)).getForecast(any(), any(), anyInt());
    }

    @Test
    void getForecast_latitudeOverflow_returnNullCurrentWeather() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getForecast(any(BigDecimal.class), any(BigDecimal.class), anyInt()))
                .thenThrow(new RuntimeException());

        assertEquals(null, service.getForecast(lat, lon, 2, provider));
        verify(clients.get(provider), times(1)).getForecast(any(), any(), anyInt());
    }

    @Test
    void getForecast_wrongProvider_returnNullCurrentWeather() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "__wrong_provider";

        if (clients.keySet().contains(provider)) {
            when(clients.get(provider).getForecast(any(BigDecimal.class), any(BigDecimal.class), anyInt()))
                    .thenThrow(new RuntimeException());
        }

        assertEquals(null, service.getForecast(lat, lon, 2, provider));
    }

    @Test
    void getForecast_nullProvider_returnNullCurrentWeather() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getForecast(any(BigDecimal.class), any(BigDecimal.class), anyInt()))
                .thenThrow(new RuntimeException());

        assertEquals(null, service.getForecast(lat, lon, 2, null));
    }

    @Test
    void getForecast_zeroDays_returnNullCurrentWeather() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getForecast(any(BigDecimal.class), any(BigDecimal.class), anyInt()))
                .thenThrow(new RuntimeException());

        assertEquals(null, service.getForecast(lat, lon, 0, null));
    }

    @Test
    void getTemperatureList_validInput_returnTemps() throws Exception {
        var provider = "openweather";

        var temp1 = new BigDecimal(15);
        var lat1 = new BigDecimal(53);
        var lon1 = new BigDecimal(27);

        var temp2 = new BigDecimal(15);
        var lat2 = new BigDecimal(50);
        var lon2 = new BigDecimal(50);

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(temp1).thenReturn(temp2);

        var temps = service.getTemperatureList(List.of(lat1, lat2), List.of(lon1, lon2), provider);

        assertEquals(2, temps.size());
        assertEquals(temp1, temps.get(0).getTemp());
        assertEquals(lat1, temps.get(0).getLat());
        assertEquals(lon1, temps.get(0).getLon());

        assertEquals(temp2, temps.get(1).getTemp());
        assertEquals(lat2, temps.get(1).getLat());
        assertEquals(lon2, temps.get(1).getLon());

        verify(clients.get(provider), times(2)).getCurrentWeather(any(), any());
    }

    @Test
    void getTemperatureList_nullCoordinates_returnNullTemps() throws Exception {
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(null);

        assertEquals(null, service.getTemperatureList(null, null, provider));
    }

    @Test
    void getTemperatureList_emptyCoordinates_throwException() throws Exception {
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(null);

        var exception = assertThrows(Exception.class, () -> service.getTemperatureList(List.of(), List.of(), provider));
        assertEquals("coordinates list required at least one location", exception.getMessage());
    }

    @Test
    void getTemperatureList_latitudeOverflow_returnNullTemps() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException());

        assertEquals(null, service.getTemperatureList(List.of(lat), List.of(lon), provider));
        verify(clients.get(provider), times(1)).getCurrentWeather(any(), any());
    }

    @Test
    void getTemperatureList_wrongProvider_returnNullTemps() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "__wrong_provider";

        if (clients.keySet().contains(provider)) {
            when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                    .thenThrow(new RuntimeException());
        }

        assertEquals(null, service.getTemperatureList(List.of(lat), List.of(lon), provider));
    }

    @Test
    void getTemperatureList_nullProvider_returnNullTemps() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException());

        assertEquals(null, service.getTemperatureList(List.of(lat), List.of(lon), null));
    }

    @Test
    void getCurrentWeatherByCity_validInput_returnCurrentWeather() throws Exception {
        var cities = Map.of(
                "Minsk", new BigDecimal(15),
                "London", new BigDecimal(10),
                "Tokyo", new BigDecimal(12),
                "Shanghai", new BigDecimal(8),
                "Warsaw", new BigDecimal(11));
        var provider = "openweather";

        for (var city : cities.entrySet()) {
            when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                    .thenReturn(city.getValue());

            assertEquals(city.getValue(), service.getCurrentWeatherByCity(city.getKey(), provider).getTemperature());
        }
        verify(clients.get(provider), times(5)).getCurrentWeather(any(), any());
    }

    @Test
    void getCurrentWeatherByCity_wrongCity_throwException() throws Exception {
        var provider = "openweather";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(new BigDecimal(15));

        var exception = assertThrows(Exception.class, () -> service.getCurrentWeatherByCity("Kobrin", provider));
        assertEquals("city not supported", exception.getMessage());
    }

    @Test
    void getForecastByCity_validInput_returnCurrentWeather() throws Exception {
        var cities = Map.of(
                "Minsk", List.of(new Forecast(LocalDateTime.of(2026, 4, 10, 12, 0), 10, 15, 10, 50)),
                "London", List.of(new Forecast(LocalDateTime.of(2026, 4, 11, 12, 0), 11, 16, 11, 51)),
                "Tokyo", List.of(new Forecast(LocalDateTime.of(2026, 4, 12, 12, 0), 12, 12, 12, 52)),
                "Shanghai", List.of(new Forecast(LocalDateTime.of(2026, 4, 13, 12, 0), 14, 14, 14, 54)),
                "Warsaw", List.of(new Forecast(LocalDateTime.of(2026, 4, 14, 12, 0), 15, 15, 15, 55)));
        var provider = "openweather";

        for (var city : cities.entrySet()) {
            when(clients.get(provider).getForecast(any(BigDecimal.class), any(BigDecimal.class), anyInt()))
                    .thenReturn(city.getValue());

            assertEquals(city.getValue(), service.getForecastByCity(city.getKey(), 1, provider));
        }
        verify(clients.get(provider), times(5)).getForecast(any(), any(), anyInt());
    }

    @Test
    void getTemperatureListByCity_wrongCity_throwException() throws Exception {
        var provider = "openweather";

        when(clients.get(provider).getForecast(any(BigDecimal.class), any(BigDecimal.class), anyInt()))
                .thenReturn(List.of(new Forecast(LocalDateTime.of(2026, 4, 10, 12, 0), 10, 15, 10, 50)));

        var exception = assertThrows(Exception.class, () -> service.getForecastByCity("Kobrin", 1, provider));
        assertEquals("city not supported", exception.getMessage());
    }

    @Test
    void getTemperatureListByCity_validInput_returnTemps() throws Exception {
        var provider = "openweather";

        var temp1 = new BigDecimal(15);
        var city1 = "Minsk";

        var temp2 = new BigDecimal(10);
        var city2 = "Tokyo";

        when(clients.get(provider).getCurrentWeather(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(temp1).thenReturn(temp2);

        var temps = service.getTemperatureListByCity(List.of(city1, city2), provider);

        assertEquals(2, temps.size());
        assertEquals(temp1, temps.get(0).getTemp());
        assertEquals(temp2, temps.get(1).getTemp());

        verify(clients.get(provider), times(2)).getCurrentWeather(any(), any());
    }
}
