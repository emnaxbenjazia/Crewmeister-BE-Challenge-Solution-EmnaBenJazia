package com.crewmeister.cmcodingchallenge.provider.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ParsedRateData {
    private String currencyCode;
    private LocalDate date;
    private BigDecimal rate;
}
