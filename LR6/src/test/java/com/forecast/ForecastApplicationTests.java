package com.forecast;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ForecastApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void weather_openWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("provider", "openweather"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data.temperature").exists());
	}

	@Test
	void weather_googleWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("provider", "google"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data.temperature").exists());
	}

	@Test
	void weather_openWeatherValidMultiple_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lat", "54.9006")
				.param("lon", "27.5590")
				.param("lon", "28.5590")
				.param("provider", "openweather"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data").isArray());
	}

	@Test
	void weather_googleWeatherValidMultiple_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lat", "54.9006")
				.param("lon", "27.5590")
				.param("lon", "28.5590")
				.param("provider", "google"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data").isArray());
	}

	@Test
	void weather_withoutLatitude_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lon", "27.5590")
				.param("provider", "openweather"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/v1/weather")
				.param("lon", "27.5590")
				.param("provider", "google"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void weather_latitudeWrongType_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "test")
				.param("lon", "27.5590")
				.param("provider", "openweather"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "test")
				.param("lon", "27.5590")
				.param("provider", "google"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void weather_latitudePosOverflow_internalServerError() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "1000")
				.param("lon", "27.5590")
				.param("provider", "openweather"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));

		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "1000")
				.param("lon", "27.5590")
				.param("provider", "google"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));
	}

	@Test
	void weather_latitudeNegOverflow_internalServerError() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "-1000")
				.param("lon", "27.5590")
				.param("provider", "openweather"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));

		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "-1000")
				.param("lon", "27.5590")
				.param("provider", "google"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));
	}

	@Test
	void weather_withoutProvider_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lon", "27.5590"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void weather_wrongProvider_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("provider", "__wrong_provider"))
				.andExpect(status().isInternalServerError());
	}

	@Test
	void forecast_openWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "openweather"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data").exists());
	}

	@Test
	void forecast_googleWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "google"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data").exists());
	}

	@Test
	void forecast_withoutLatitude_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "openweather"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/v1/forecast")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "google"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void forecast_latitudeWrongType_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "test")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "openweather"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "test")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "google"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void forecast_latitudePosOverflow_internalServerError() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "1000")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "openweather"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));

		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "1000")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "google"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));
	}

	@Test
	void forecast_latitudeNegOverflow_internalServerError() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "-1000")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "openweather"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));

		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "-1000")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "google"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));
	}

	@Test
	void forecast_zeroDays_internalServerError() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "-1000")
				.param("lon", "27.5590")
				.param("days", "0")
				.param("provider", "openweather"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));

		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "-1000")
				.param("lon", "27.5590")
				.param("days", "0")
				.param("provider", "google"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value(500))
				.andExpect(jsonPath("$.message").value("Failed to get weather data"));
	}

	@Test
	void forecast_withoutDays_internalServerError() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "-1000")
				.param("lon", "27.5590")
				.param("provider", "openweather"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "-1000")
				.param("lon", "27.5590")
				.param("provider", "google"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void forecast_withoutProvider_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("days", "2"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void forecast_wrongProvider_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/forecast")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("days", "2")
				.param("provider", "__wrong_provider"))
				.andExpect(status().isInternalServerError());
	}

	@Test
	void weatherCity_openWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather/city")
				.param("city", "Minsk")
				.param("provider", "openweather"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data.temperature").exists());
	}

	@Test
	void weatherCity_googleWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather/city")
				.param("city", "Minsk")
				.param("provider", "google"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data.temperature").exists());
	}

	@Test
	void weatherCity_openWeatherValidMultiple_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather/city")
				.param("city", "Minsk")
				.param("city", "Tokyo")
				.param("provider", "openweather"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data").isArray());
	}

	@Test
	void weatherCity_googleWeatherValidMultiple_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather/city")
				.param("city", "Minsk")
				.param("city", "London")
				.param("provider", "google"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data").isArray());
	}

	@Test
	void forecastCity_openWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/forecast/city")
				.param("city", "Minsk")
				.param("days", "2")
				.param("provider", "openweather"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data").exists());
	}

	@Test
	void forecastCity_googleWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/forecast/city")
				.param("city", "London")
				.param("days", "2")
				.param("provider", "google"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"))
				.andExpect(jsonPath("$.data").exists());
	}
}
