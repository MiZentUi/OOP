package com.forecast.config;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.forecast.client.WeatherDataClient;
import com.forecast.property.GoogleWeatherProperties;
import com.forecast.property.OpenWeatherProperties;

@Configuration
public class ClientsConfig {

    @Bean
    RestClient openWeatherRestClient(OpenWeatherProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultUriVariables(Map.of("apiKey", properties.getApiKey()))
                .build();
    }

    @Bean
    RestClient googleWeatherRestClient(GoogleWeatherProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultUriVariables(Map.of("apiKey", properties.getApiKey()))
                .build();
    }

    @Bean
    Map<String, WeatherDataClient> weatherClientsByProviderName(List<WeatherDataClient> clients) {
        return clients.stream().collect(Collectors.toMap(WeatherDataClient::getProviderName, c -> c));
    }
}
