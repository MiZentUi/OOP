package com.forecast.model;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LocationTemperature {
    private BigDecimal lat;
    private BigDecimal lon;
    private BigDecimal temp;
}
