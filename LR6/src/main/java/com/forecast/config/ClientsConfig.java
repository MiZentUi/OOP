package com.forecast.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.forecast.property.OpenWeatherProperties;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class ClientsConfig {
    private final OpenWeatherProperties openWeatherProperties;

    @Bean
    RestClient openWeatherRestClient() {
        return RestClient.builder()
                .baseUrl(openWeatherProperties.getBaseUrl())
                .defaultUriVariables(Map.of("apiKey", openWeatherProperties.getApiKey()))
                .build();
    }
}
