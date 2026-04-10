package com.forecast.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.forecast.service.WeatherService;
import com.forecast.dto.StatusResponse;
import com.forecast.dto.SuccessResponse;
import com.forecast.model.CurrentWeather;
import com.forecast.model.LocationTemperature;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "weather", description = "Weather API")
public class WeatherController {
    private final WeatherService service;

    @GetMapping("/weather")
    @Operation(summary = "Get Current Weather", description = "Returns current weather for given coordinates")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request"),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    public ResponseEntity<?> getCurrentWeather(
            @Parameter(description = "Latitude", required = true, example = "53.9006") @RequestParam List<BigDecimal> lat,
            @Parameter(description = "Longitude", required = true, example = "27.5590") @RequestParam List<BigDecimal> lon,
            @Parameter(description = "Weather provider", required = true, example = "openweather") @RequestParam String provider) {

        try {
            var size = Math.min(lat.size(), lon.size());
            if (size == 1) {
                CurrentWeather result = service.getCurrentWeather(lat.get(0), lon.get(0), provider);
                if (result == null) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new StatusResponse(500, "Failed to get weather data"));
                }
                return ResponseEntity.ok(new SuccessResponse<>(200, "Success", result));
            } else {
                List<LocationTemperature> result = service.getTemperatureList(lat, lon, provider);
                if (result == null) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new StatusResponse(500, "Failed to get weather data"));
                }
                return ResponseEntity.ok(new SuccessResponse<>(200, "Success", result));
            }
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new StatusResponse(400, "invalid coordinates"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new StatusResponse(500, e.getMessage()));
        }
    }

    @GetMapping("/forecast")
    @Operation(summary = "Get Forecast", description = "Returns forecast for given coordinates")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request"),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    public ResponseEntity<?> getForecast(
            @Parameter(description = "Latitude", required = true, example = "53.9006") @RequestParam BigDecimal lat,
            @Parameter(description = "Longitude", required = true, example = "27.5590") @RequestParam BigDecimal lon,
            @Parameter(description = "Days count", required = true, example = "2") @RequestParam int days,
            @Parameter(description = "Weather provider", required = true, example = "openweather") @RequestParam String provider) {

        try {
            var result = service.getForecast(lat, lon, days, provider);

            if (result == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(new StatusResponse(500, "Failed to get weather data"));
            }

            return ResponseEntity.ok(new SuccessResponse<>(200, "Success", result));
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new StatusResponse(400, "invalid coordinates"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new StatusResponse(500, e.getMessage()));
        }
    }

    @GetMapping("/weather/city")
    @Operation(summary = "Get Current Weather", description = "Returns current weather for given city")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request"),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    public ResponseEntity<?> getCurrentWeatherByCity(
            @Parameter(description = "City", required = true, example = "Minsk") @RequestParam List<String> city,
            @Parameter(description = "Weather provider", required = true, example = "openweather") @RequestParam String provider) {

        try {
            if (city.size() == 1) {
                CurrentWeather result = service.getCurrentWeatherByCity(city.get(0), provider);
                if (result == null) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new StatusResponse(500, "Failed to get weather data"));
                }
                return ResponseEntity.ok(new SuccessResponse<>(200, "Success", result));
            } else {
                List<LocationTemperature> result = service.getTemperatureListByCity(city, provider);
                if (result == null) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new StatusResponse(500, "Failed to get weather data"));
                }
                return ResponseEntity.ok(new SuccessResponse<>(200, "Success", result));
            }
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new StatusResponse(400, "invalid coordinates"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new StatusResponse(500, e.getMessage()));
        }
    }

    @GetMapping("/forecast/city")
    @Operation(summary = "Get Forecast", description = "Returns forecast for given city")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request"),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    public ResponseEntity<?> getForecast(
            @Parameter(description = "City", required = true, example = "Minsk") @RequestParam String city,
            @Parameter(description = "Days count", required = true, example = "2") @RequestParam int days,
            @Parameter(description = "Weather provider", required = true, example = "openweather") @RequestParam String provider) {

        try {
            var result = service.getForecastByCity(city, days, provider);

            if (result == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(new StatusResponse(500, "Failed to get weather data"));
            }

            return ResponseEntity.ok(new SuccessResponse<>(200, "Success", result));
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new StatusResponse(400, "invalid coordinates"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new StatusResponse(500, e.getMessage()));
        }
    }
}
