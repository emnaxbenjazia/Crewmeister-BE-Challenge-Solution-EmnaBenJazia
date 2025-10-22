package com.crewmeister.cmcodingchallenge.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyRateDto {
    private LocalDate date;
    private String currencyCode;
    private String currencyDescription;
    private BigDecimal convRate;
}
