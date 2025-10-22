package com.crewmeister.cmcodingchallenge.config;

import com.crewmeister.cmcodingchallenge.provider.csv.BundesbankDataProvider;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedCurrencyData;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedRateData;
import com.crewmeister.cmcodingchallenge.service.CurrencyService;
import com.crewmeister.cmcodingchallenge.service.CurrencyRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    
    private final BundesbankDataProvider provider;
    private final CurrencyService currencyService;
    private final CurrencyRateService currencyRateService;

    @Override
    public void run(String... args) {

        log.info("Starting ingestion and updates...");

        log.info("Starting Currencies ingestion...");
        List<ParsedCurrencyData> currencies = provider.loadAllCurrencyMetadata();
        currencyService.ingestCurrencies(currencies);

        log.info("Starting Rates ingestion...");
        List<ParsedRateData> rates = provider.loadAllRates();
        currencyRateService.ingestRates(rates);


        log.info("Checking for newer exchange rate data...");
        currencyRateService.updateMissingRates();

        log.info("Data ingestion finished.");
    }
}
