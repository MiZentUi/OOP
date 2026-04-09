package com.forecast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.net.URI;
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
}
