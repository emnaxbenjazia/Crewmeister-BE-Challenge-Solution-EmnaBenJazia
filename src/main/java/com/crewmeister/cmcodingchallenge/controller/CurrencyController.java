package com.crewmeister.cmcodingchallenge.controller;

import com.crewmeister.cmcodingchallenge.dto.CurrencyDto;
import com.crewmeister.cmcodingchallenge.dto.CurrencyRateDto;
import com.crewmeister.cmcodingchallenge.service.CurrencyService;
import com.crewmeister.cmcodingchallenge.service.CurrencyRateService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService currencyService;
    private final CurrencyRateService currencyRateService;

    @GetMapping("/currencies")
    public List<CurrencyDto> getCurrencies() {
        return currencyService.listCurrencies();
    }

    @GetMapping("/rates")
    public List<CurrencyRateDto> getRatesByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {
        return currencyRateService.getRatesByDate(date);
    }

    @GetMapping("/rates/all")
    public Page<CurrencyRateDto> getAllRates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return currencyRateService.getAllRates(pageable);
    }


    @GetMapping("/rates/{currencyCode}")
    public CurrencyRateDto getRateByCurrency(
            @PathVariable String currencyCode,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {
        return currencyRateService.getRateByDate(currencyCode, date);
    }

    @GetMapping("/convert")
    public BigDecimal convert(
            @RequestParam String from,
            @RequestParam(required = false, defaultValue = "EUR") String to,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return currencyRateService.convert(from, to, amount, date);
    }

}
