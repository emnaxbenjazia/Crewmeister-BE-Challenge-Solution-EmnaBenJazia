package com.crewmeister.cmcodingchallenge.service;

import com.crewmeister.cmcodingchallenge.dto.CurrencyDto;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedCurrencyData;

import java.util.List;

public interface CurrencyService {

    List<CurrencyDto> listCurrencies();

    void ingestCurrencies(List<ParsedCurrencyData> parsedList);
}
