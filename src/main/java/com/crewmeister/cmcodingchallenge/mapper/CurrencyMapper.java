package com.crewmeister.cmcodingchallenge.mapper;

import com.crewmeister.cmcodingchallenge.dto.CurrencyDto;
import com.crewmeister.cmcodingchallenge.model.Currency;
import java.util.List;
import java.util.stream.Collectors;

public class CurrencyMapper {

    public static CurrencyDto toDto(Currency currency) {
        return CurrencyDto.builder()
                .code(currency.getCode())
                .description(currency.getDescription())
                .build();
    }

    public static List<CurrencyDto> toDtoList(List<Currency> currencies) {
        return currencies.stream()
                .map(CurrencyMapper::toDto)
                .collect(Collectors.toList());
    }
}
