package com.crewmeister.cmcodingchallenge.provider.api;

import java.time.LocalDate;

public interface BundesbankApiClient {
    int fetchAndSaveNewRatesForCurrency(String currencyCode, LocalDate startDate, LocalDate endDate);
}

