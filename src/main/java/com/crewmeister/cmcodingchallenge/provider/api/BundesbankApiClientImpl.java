package com.crewmeister.cmcodingchallenge.provider.api;

import com.crewmeister.cmcodingchallenge.model.Currency;
import com.crewmeister.cmcodingchallenge.model.CurrencyRate;
import com.crewmeister.cmcodingchallenge.provider.csv.BundesbankCsvParser;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedRateData;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRateRepository;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;


import java.io.BufferedReader;
import java.io.StringReader;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BundesbankApiClientImpl implements BundesbankApiClient {

    private final CurrencyRepository currencyRepository;
    private final CurrencyRateRepository rateRepository;
    private final BundesbankCsvParser csvParser;

    @Value("${bundesbank.api.url}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public int fetchAndSaveNewRatesForCurrency(String code, LocalDate startDate, LocalDate endDate) {
        if ("EUR".equalsIgnoreCase(code)) return 0;

        String url = String.format(
            "%sD.%s.EUR.BB.AC.000?format=csv&startPeriod=%s&endPeriod=%s&detail=dataonly",
            baseUrl, code, startDate, endDate
        );

        int added = 0;
        try {
                HttpHeaders headers = new HttpHeaders();
                headers.add("Accept-Language", "en-US");
                HttpEntity<Void> entity = new HttpEntity<>(headers);

                ResponseEntity<String> responseEntity =
                        restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
                String response = responseEntity.getBody();           
                
                if (response == null || response.isEmpty()) {
                log.info("No response for {}", code);
                return 0;
            }

            List<ParsedRateData> parsedRates =
                csvParser.parseRatesFromReader(new BufferedReader(new StringReader(response)), code);

            if (parsedRates.isEmpty()) {
            return 0;
            }

            Currency currency = currencyRepository.findById(code).orElse(null);
            if (currency == null) return 0;

            for (ParsedRateData r : parsedRates) {
                if (!rateRepository.existsByDateAndCurrency_Code(r.getDate(), r.getCurrencyCode())) {
                    rateRepository.save(
                        CurrencyRate.builder()
                            .date(r.getDate())
                            .currency(currency)
                            .convRate(r.getRate()) 
                            .build()
                    );
                    added++;
                }
            }

        } catch (Exception e) {
            log.error("Failed to fetch rates for {}: {}", code, e.getMessage());
        }

        return added;
    }




}
