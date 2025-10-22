package com.crewmeister.cmcodingchallenge.mapper;

import com.crewmeister.cmcodingchallenge.dto.CurrencyRateDto;
import com.crewmeister.cmcodingchallenge.model.CurrencyRate;
import java.util.List;
import java.util.stream.Collectors;

public class CurrencyRateMapper {

    public static CurrencyRateDto toDto(CurrencyRate rate) {
        return CurrencyRateDto.builder()
                .date(rate.getDate())
                .currencyCode(rate.getCurrency().getCode())
                .currencyDescription(rate.getCurrency().getDescription())
                .convRate(rate.getConvRate())
                .build();
    }

    public static List<CurrencyRateDto> toDtoList(List<CurrencyRate> rates) {
        return rates.stream()
                .map(CurrencyRateMapper::toDto)
                .collect(Collectors.toList());
    }
}
