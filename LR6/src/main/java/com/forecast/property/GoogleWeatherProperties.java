package com.forecast.property;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.google-weather")
public class GoogleWeatherProperties {
    private String baseUrl;
    private String apiKey;
}
