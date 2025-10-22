package com.crewmeister.cmcodingchallenge.service;

import com.crewmeister.cmcodingchallenge.dto.CurrencyRateDto;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedRateData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CurrencyRateService {

    List<CurrencyRateDto> getRatesByDate(LocalDate date);

    Page<CurrencyRateDto> getAllRates(Pageable pageable);

    CurrencyRateDto getRateByDate(String currencyCode, LocalDate date);

    BigDecimal convert(String fromCurrency, String toCurrency, BigDecimal amount, LocalDate date);

    void ingestRates(List<ParsedRateData> parsedRates);

    void updateMissingRates();
}
