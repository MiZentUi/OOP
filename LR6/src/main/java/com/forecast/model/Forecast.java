package com.forecast.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Forecast {
    private LocalDateTime dateTime;
    private double minTemperature;
    private double maxTemperature;
    private double windSpeed;
    private double humidity;
}
