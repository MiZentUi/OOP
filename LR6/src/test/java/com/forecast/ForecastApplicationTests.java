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
	void weatherController_openWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("provider", "openweather"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"));
	}

	@Test
	void weatherController_googleWeatherValid_success() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("provider", "google"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.message").value("Success"));
	}

	@Test
	void weatherController_withoutLatitude_badRequest() throws Exception {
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
	void weatherController_latitudeWrongType_badRequest() throws Exception {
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
	void weatherController_latitudePosOverflow_internalServerError() throws Exception {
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
	void weatherController_latitudeNegOverflow_internalServerError() throws Exception {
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
	void weatherController_withoutProvider_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lon", "27.5590"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void weatherController_wrongProvider_badRequest() throws Exception {
		mockMvc.perform(get("/api/v1/weather")
				.param("lat", "53.9006")
				.param("lon", "27.5590")
				.param("provider", "__wrong_provider"))
				.andExpect(status().isInternalServerError());
	}
}
