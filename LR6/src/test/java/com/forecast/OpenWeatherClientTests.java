package com.forecast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.function.Function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

import com.forecast.client.OpenWeatherClient;

@SpringBootTest
public class OpenWeatherClientTests {

    @MockitoBean(name = "openWeatherRestClient")
    private RestClient restClient;

    @Autowired
    private OpenWeatherClient client;

    private RestClient.ResponseSpec response = mock(RestClient.ResponseSpec.class);

    @BeforeEach
    @SuppressWarnings({ "unchecked" })
    void restClientInit() {
        var request = mock(RestClient.RequestHeadersUriSpec.class);

        when(restClient.get()).thenReturn(request);
        when(request.uri(Mockito.<Function<UriBuilder, URI>>any())).thenReturn(request);
        when(request.retrieve()).thenReturn(response);
    }

    @Test
    void getCurrentWeather_validInput_returnTemp() throws Exception {
        var body = "{\"main\": {\"temp\": 15}}";
        var temp = new BigDecimal(15);
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        assertEquals(temp, client.getCurrentWeather(lat, lon));
    }

    @Test
    void getCurrentWeather_wrongBody_throwsException() throws Exception {
        var body = "{\"main\": {}}";
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getCurrentWeather(lat, lon));
        assertEquals(exception.getMessage(), "failed to decode response: missing temperature data");
    }

    @Test
    void getCurrentWeather_emptyBody_throwsException() throws Exception {
        var body = "";
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getCurrentWeather(lat, lon));
        assertEquals(exception.getMessage(), "failed to decode response: missing json in body");
    }

    @Test
    void getCurrentWeather_nullCoordinates_throwsException() throws Exception {
        var body = "{\"main\": {\"temp\": 15}}";

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getCurrentWeather(null, null));
        assertEquals(exception.getMessage(), "coordinates must be not null");
    }

    @Test
    void getCurrentWeather_latitudeOverflow_throwsException() throws Exception {
        var body = "{\"main\": {\"temp\": 15}}";
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getCurrentWeather(lat, lon));
        assertEquals(exception.getMessage(), "coordinates must be in bounds (lat: -90..90, lon: -180..180)");
    }

    private final String validForecastBody = """
            {
              "cod": "200",
              "message": 0,
              "cnt": 2,
              "list": [
                {
                  "dt": 1775811600,
                  "main": {
                    "temp": 3.84,
                    "feels_like": -0.33,
                    "temp_min": 3,
                    "temp_max": 6,
                    "pressure": 1018,
                    "sea_level": 1018,
                    "grnd_level": 997,
                    "humidity": 66,
                    "temp_kf": -2.37
                  },
                  "weather": [
                    {
                      "id": 804,
                      "main": "Clouds",
                      "description": "overcast clouds",
                      "icon": "04d"
                    }
                  ],
                  "clouds": {
                    "all": 87
                  },
                  "wind": {
                    "speed": 5,
                    "deg": 351,
                    "gust": 6.71
                  },
                  "visibility": 10000,
                  "pop": 0,
                  "sys": {
                    "pod": "d"
                  },
                  "dt_txt": "2026-04-10 09:00:00"
                },
                {
                  "dt": 1776006000,
                  "main": {
                      "temp": 6.17,
                      "feels_like": 3.39,
                      "temp_min": 6,
                      "temp_max": 6,
                      "pressure": 1021,
                      "sea_level": 1021,
                      "grnd_level": 1000,
                      "humidity": 68,
                      "temp_kf": 0
                  },
                  "weather": [
                      {
                      "id": 500,
                      "main": "Rain",
                      "description": "light rain",
                      "icon": "10d"
                      }
                  ],
                  "clouds": {
                      "all": 70
                  },
                  "wind": {
                      "speed": 3,
                      "deg": 41,
                      "gust": 3.94
                  },
                  "visibility": 10000,
                  "pop": 0.31,
                  "rain": {
                      "3h": 0.25
                  },
                  "sys": {
                      "pod": "d"
                  },
                  "dt_txt": "2026-04-12 15:00:00"
                }
              ]
            }
            """;

    @Test
    void getForecast_validInput_returnForecastList() throws Exception {
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(validForecastBody, HttpStatus.OK));

        var forecast = client.getForecast(lat, lon, 2);

        var firstForecast = forecast.get(0);
        assertEquals(LocalDate.of(2026, 4, 10), firstForecast.getDateTime().toLocalDate());
        assertEquals(3, firstForecast.getMinTemperature());
        assertEquals(6, firstForecast.getMaxTemperature());
        assertEquals(5, firstForecast.getWindSpeed());
        assertEquals(66, firstForecast.getHumidity());

        var secondForecast = forecast.get(1);
        assertEquals(LocalDate.of(2026, 4, 12), secondForecast.getDateTime().toLocalDate());
        assertEquals(6, secondForecast.getMinTemperature());
        assertEquals(6, secondForecast.getMaxTemperature());
        assertEquals(3, secondForecast.getWindSpeed());
        assertEquals(68, secondForecast.getHumidity());
    }

    @Test
    void getForecast_wrongBody_throwsException() throws Exception {
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>("\"forecastDays\": [{}]", HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getForecast(lat, lon, 2));
        assertEquals(exception.getMessage(), "failed to decode response: missing forecast data in body");
    }

    @Test
    void getForecast_emptyBody_throwsException() throws Exception {
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>("", HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getForecast(lat, lon, 2));
        assertEquals(exception.getMessage(), "failed to decode response: missing json in body");
    }

    @Test
    void getForecast_nullCoordinates_throwsException() throws Exception {
        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(validForecastBody, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getForecast(null, null, 2));
        assertEquals(exception.getMessage(), "coordinates must be not null");
    }

    @Test
    void getForecast_latitudeOverflow_throwsException() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(validForecastBody, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getForecast(lat, lon, 2));
        assertEquals(exception.getMessage(), "coordinates must be in bounds (lat: -90..90, lon: -180..180)");
    }

    @Test
    void getForecast_zeroDays_throwsException() throws Exception {
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(validForecastBody, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getForecast(lat, lon, 0));
        assertEquals(exception.getMessage(), "days value must be positive");
    }
}
