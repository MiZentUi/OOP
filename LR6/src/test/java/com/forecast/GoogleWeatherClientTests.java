package com.forecast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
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

import com.forecast.client.GoogleWeatherClient;

@SpringBootTest
public class GoogleWeatherClientTests {

    @MockitoBean(name = "googleWeatherRestClient")
    private RestClient restClient;

    @Autowired
    private GoogleWeatherClient client;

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
        var body = "{\"temperature\": {\"degrees\": 15}}";
        var temp = new BigDecimal(15);
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        assertEquals(temp, client.getCurrentWeather(lat, lon));
    }

    @Test
    void getCurrentWeather_wrongBody_throwsException() throws Exception {
        var body = "{\"temperature\": {}}";
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getCurrentWeather(lat, lon));
        assertEquals(exception.getMessage(), "failed to decode response: missing temperature degrees data");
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
        var body = "{\"temperature\": {\"degrees\": 15}}";

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getCurrentWeather(null, null));
        assertEquals(exception.getMessage(), "coordinates must be not null");
    }

    @Test
    void getCurrentWeather_latitudeOverflow_throwsException() throws Exception {
        var body = "{\"temperature\": {\"degrees\": 15}}";
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(body, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getCurrentWeather(lat, lon));
        assertEquals(exception.getMessage(), "coordinates must be in bounds (lat: -90..90, lon: -180..180)");
    }

    private final String validForecastBody = """
            {
              "forecastDays": [
                {
                  "interval": {
                      "startTime": "2025-02-10T15:00:00Z",
                      "endTime": "2025-02-11T15:00:00Z"
                  },
                  "displayDate": {
                    "year": 2025,
                    "month": 2,
                    "day": 10
                  },
                  "daytimeForecast": {
                    "relativeHumidity": 54,
                    "wind": {
                      "speed": {
                        "value": 6,
                        "unit": "KILOMETERS_PER_HOUR"
                      }
                    }
                  },
                  "maxTemperature": {
                    "degrees": 13,
                    "unit": "CELSIUS"
                  },
                  "minTemperature": {
                    "degrees": 1,
                    "unit": "CELSIUS"
                  }
                },
                {
                  "interval": {
                      "startTime": "2025-02-11T15:00:00Z",
                      "endTime": "2025-02-12T15:00:00Z"
                  },
                  "displayDate": {
                    "year": 2025,
                    "month": 2,
                    "day": 11
                  },
                  "daytimeForecast": {
                    "relativeHumidity": 64,
                    "wind": {
                      "speed": {
                        "value": 10,
                        "unit": "KILOMETERS_PER_HOUR"
                      }
                    }
                  },
                  "maxTemperature": {
                    "degrees": 15,
                    "unit": "CELSIUS"
                  },
                  "minTemperature": {
                    "degrees": 10,
                    "unit": "CELSIUS"
                  }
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
        assertEquals(LocalDate.of(2025, 2, 10), firstForecast.getDateTime().toLocalDate());
        assertEquals(1, firstForecast.getMinTemperature());
        assertEquals(13, firstForecast.getMaxTemperature());
        assertEquals(6, firstForecast.getWindSpeed());
        assertEquals(54, firstForecast.getHumidity());

        var secondForecast = forecast.get(1);
        assertEquals(LocalDate.of(2025, 2, 11), secondForecast.getDateTime().toLocalDate());
        assertEquals(10, secondForecast.getMinTemperature());
        assertEquals(15, secondForecast.getMaxTemperature());
        assertEquals(10, secondForecast.getWindSpeed());
        assertEquals(64, secondForecast.getHumidity());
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
        assertEquals("failed to decode response: missing json in body", exception.getMessage());
    }

    @Test
    void getForecast_nullCoordinates_throwsException() throws Exception {
        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(validForecastBody, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getForecast(null, null, 2));
        assertEquals("coordinates must be not null", exception.getMessage());
    }

    @Test
    void getForecast_latitudeOverflow_throwsException() throws Exception {
        var lat = new BigDecimal(1000);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(validForecastBody, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getForecast(lat, lon, 2));
        assertEquals("coordinates must be in bounds (lat: -90..90, lon: -180..180)", exception.getMessage());
    }

    @Test
    void getForecast_zeroDays_throwsException() throws Exception {
        var lat = new BigDecimal(53);
        var lon = new BigDecimal(27);

        when(response.toEntity(String.class))
                .thenReturn(new ResponseEntity<>(validForecastBody, HttpStatus.OK));

        var exception = assertThrows(Exception.class, () -> client.getForecast(lat, lon, 0));
        assertEquals("days value must be positive", exception.getMessage());
    }
}
